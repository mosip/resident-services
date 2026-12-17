#!/bin/bash
# Uninstalls Resident OIDC partner-onboarder helm
## Usage: ./delete.sh [kubeconfig]

if [ $# -ge 1 ] ; then
  export KUBECONFIG=$1
fi

function deleting_onboarder() {
  NS=resident
  RELEASE_NAME=resident-oidc-partner-onboarder
  while true; do
      read -p "Are you sure you want to delete $RELEASE_NAME helm chart?(Y/n) " yn
      if [[ $yn = "Y" ]] || [[ $yn = "y" ]]; then
        echo Deleting $RELEASE_NAME helm
        helm -n $NS delete $RELEASE_NAME
        break
      else
        break
      fi
  done
  return 0
}

# set commands for error handling.
set -e
set -o errexit   ## set -e : exit the script if any statement returns a non-true return value
set -o nounset   ## set -u : exit the script if you try to use an uninitialised variable
set -o errtrace  # trace ERR through 'time command' and other functions
set -o pipefail  # trace ERR through pipes
deleting_onboarder   # calling function
