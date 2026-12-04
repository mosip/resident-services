#!/bin/bash
# Onboards the Resident OIDC partner (OIDC client used by Resident portal to login via eSignet)
# and wires the generated client id into config-server for the Resident service.
## Usage: ./install.sh [kubeconfig]

if [ $# -ge 1 ] ; then
  export KUBECONFIG=$1
fi

NS=resident
CHART_VERSION=1.4.0
RELEASE_NAME=resident-oidc-partner-onboarder
COPY_UTIL=../deploy/copy_cm_func.sh

echo Create $NS namespace
kubectl create ns $NS || true

function installing_onboarder() {

  read -p "Is values.yaml for onboarder chart set correctly as part of pre-requisites? (Y/n) : " yn;
  if [[ $yn != "Y" ]] && [[ $yn != "y" ]] ; then
    echo "Please update values.yaml and re-run the script; EXITING;"
    exit 1;
  fi

  echo "Do you have public domain & valid SSL? (Y/n) "
  echo "Y: if you have public domain & valid ssl certificate"
  echo "n: If you don't have a public domain and a valid SSL certificate. Note: It is recommended to use this option only in development environments."
  read -p "" flag

  if [ -z "$flag" ]; then
    echo "'flag' was not provided; EXITING;"
    exit 1;
  fi
  ENABLE_INSECURE=''
  if [ "$flag" = "n" ]; then
    ENABLE_INSECURE='--set onboarding.configmaps.onboarding.ENABLE_INSECURE=true';
  fi

  NFS_OPTION=''
  S3_OPTION=''
  push_reports_to_s3=false
  config_complete=false  # flag to check if S3 or NFS is configured
  while [ "$config_complete" = false ]; do
    read -p "Do you have S3 details for storing Onboarder reports? (Y/n) : " ans
    if [[ "$ans" == "y" || "$ans" == "Y" ]]; then
      read -p "Please provide S3 host: " s3_host
      if [[ -z $s3_host ]]; then
        echo "S3 host not provided; EXITING;"
        exit 1;
      fi
      read -p "Please provide S3 region: " s3_region
      if [[ $s3_region == *[' !@#$%^&*()+']* ]]; then
        echo "S3 region should not contain spaces or special characters; EXITING;"
        exit 1;
      fi
      read -p "Please provide S3 bucket: " s3_bucket
      if [[ -z $s3_bucket ]]; then
        echo "S3 bucket not provided; EXITING;"
        exit 1;
      fi
      if [[ $s3_bucket == *[' !@#$%^&*()+']* ]]; then
        echo "S3 bucket should not contain spaces or special characters; EXITING;"
        exit 1;
      fi
      read -p "Please provide S3 access key: " s3_user_key
      if [[ -z $s3_user_key ]]; then
        echo "S3 access key not provided; EXITING;"
        exit 1;
      fi
      read -s -p "Please provide S3 secret key: " s3_secret_key
      echo
      if [[ -z $s3_secret_key ]]; then
        echo "S3 secret key not provided; EXITING;"
        exit 1;
      fi
      S3_OPTION="--set onboarding.configmaps.s3.s3-host=$s3_host --set onboarding.configmaps.s3.s3-user-key=$s3_user_key --set onboarding.configmaps.s3.s3-region=$s3_region --set onboarding.configmaps.s3.s3-bucket-name=$s3_bucket --set onboarding.secrets.s3.s3-user-secret=$s3_secret_key"
      push_reports_to_s3=true
      config_complete=true
    elif [[ "$ans" == "n" || "$ans" == "N" ]]; then
      push_reports_to_s3=false
      read -p "Since S3 details are not available, do you want to use NFS directory mount for storing reports? (y/n) : " answer
      if [[ $answer == "Y" ]] || [[ $answer == "y" ]]; then
        read -p "Please provide NFS Server IP: " nfs_server
        if [[ -z $nfs_server ]]; then
          echo "NFS server not provided; EXITING."
          exit 1;
        fi
        read -p "Please provide NFS directory to store reports from NFS server (e.g. /srv/nfs/mosip/<sandbox>/onboarder/), make sure permission is 777 for the folder: " nfs_path
        if [[ -z $nfs_path ]]; then
          echo "NFS Path not provided; EXITING."
          exit 1;
        fi
        NFS_OPTION="--set onboarding.volumes.reports.nfs.server=$nfs_server --set onboarding.volumes.reports.nfs.path=$nfs_path"
        config_complete=true
      else
        echo "Please rerun the script with either S3 or NFS server details."
        exit 1;
      fi
    else
      echo "Invalid input. Please respond with Y (yes) or N (no)."
    fi
  done

  # NOTE: Istio injection is intentionally NOT disabled at namespace level since the resident
  # service runs in this namespace with Istio. The onboarder chart disables the sidecar on its
  # own pods via `sidecar.istio.io/inject: "false"` annotation.
  helm repo update

  echo Copy configmaps
  $COPY_UTIL configmap global default $NS
  $COPY_UTIL configmap keycloak-env-vars keycloak $NS
  $COPY_UTIL configmap keycloak-host keycloak $NS

  echo Copy secrets
  $COPY_UTIL secret keycloak keycloak $NS
  $COPY_UTIL secret keycloak-client-secrets keycloak $NS

  # The onboarder job writes the `resident-oidc-onboarder-key` secret into the namespace
  # configured as `ns_esignet`. Point it at the resident namespace so that the secret is
  # created alongside the resident service (the job only has RBAC within its own namespace).
  echo Onboarding Resident OIDC partner
  helm -n $NS install $RELEASE_NAME mosip/partner-onboarder \
    $NFS_OPTION \
    $S3_OPTION \
    --set onboarding.variables.push_reports_to_s3=$push_reports_to_s3 \
    --set onboarding.configmaps.onboarder-namespace.ns_esignet=$NS \
    $ENABLE_INSECURE \
    -f values.yaml \
    --version $CHART_VERSION \
    --wait --wait-for-jobs

  echo Updating Resident OIDC Client ID in config-server
  $COPY_UTIL secret resident-oidc-onboarder-key $NS config-server
  kubectl -n config-server set env --keys=resident-oidc-clientid --from secret/resident-oidc-onboarder-key deployment/config-server --prefix=SPRING_CLOUD_CONFIG_SERVER_OVERRIDES_
  kubectl -n config-server rollout restart deploy config-server
  kubectl -n config-server get deploy -o name | xargs -n1 -t kubectl -n config-server rollout status

  if kubectl -n $NS get deploy resident >/dev/null 2>&1; then
    echo Restarting Resident service to pick up the Resident OIDC Client ID
    kubectl -n $NS rollout restart deploy resident
    kubectl -n $NS rollout status deploy resident
  else
    echo "Resident deployment not found in $NS namespace; it will pick up the Resident OIDC Client ID once installed."
  fi

  echo Resident OIDC Client ID updated successfully.
  echo "Partner onboarder executed and reports are moved to S3 or NFS. Please check the reports to make sure the partner was onboarded successfully."
  return 0
}

# set commands for error handling.
set -e
set -o errexit   ## set -e : exit the script if any statement returns a non-true return value
set -o nounset   ## set -u : exit the script if you try to use an uninitialised variable
set -o errtrace  # trace ERR through 'time command' and other functions
set -o pipefail  # trace ERR through pipes
installing_onboarder   # calling function
