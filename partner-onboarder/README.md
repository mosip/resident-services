# Resident OIDC Partner Onboarder

## Overview
Onboards the default Resident OIDC partner (`mpartner-default-resident-oidc`) and creates the OIDC client used by the
Resident portal to log in via eSignet. Refer [mosip-onboarding repo](https://github.com/mosip/mosip-onboarding).

This was earlier done as part of the eSignet partner onboarder (`esignet-resident-oidc-partner-onboarder`). From eSignet
`1.5.x` onwards the eSignet onboarder only onboards the eSignet MISP partner, hence the Resident OIDC partner is now
onboarded from this repository.

On successful onboarding:
* The OIDC client id is stored in the `resident-oidc-onboarder-key` secret in the `resident` namespace.
* The secret is copied to the `config-server` namespace and exposed to config-server as the `resident-oidc-clientid`
  placeholder (`SPRING_CLOUD_CONFIG_SERVER_OVERRIDES_resident-oidc-clientid`).
* `config-server` and `resident` deployments are restarted to pick up the client id.

## Prerequisites
* Keycloak, Keymanager, PMS (partner-manager & policy-manager), eSignet and config-server are deployed and running.
* `mosip-resident-host` and `mosip-api-internal-host` are set in the `global` configmap of the `default` namespace.
* Reports storage, either:
  * S3 details (host, region, bucket, access key & secret key), or
  * an NFS directory for onboarder reports:
    ```
    mkdir -p /srv/nfs/mosip/<sandbox>/onboarder/
    chmod 777 /srv/nfs/mosip/<sandbox>/onboarder
    ```
    and the following entry added to `/etc/exports` on the NFS server:
    ```
    /srv/nfs/mosip/<sandbox>/onboarder *(ro,sync,no_root_squash,no_all_squash,insecure,subtree_check)
    ```

## Overriding onboarding properties
* The Resident OIDC partner, policy and OIDC client details are taken from the
  [resident-oidc.properties](https://github.com/mosip/mosip-onboarding/blob/v1.4.0/properties/resident-oidc.properties)
  file baked into the onboarder image.
* To override them, update `onboarding.propertiesOverride.resident-oidc` in `values.yaml`. Only the keys present
  there override the defaults; remove a key to keep its default.
* For example, if onboarding fails with a "policy group/policy/partner already exists" error, set a new
  `PARTNER_KC_USERNAME` / `POLICY_NAME` / `POLICY_GROUP_NAME`, delete the onboarder using `./delete.sh` and re-run `./install.sh`.
* `CLIENT_NAME_LANG_MAP` / `ADDITIONAL_CONFIG` take raw JSON as a quoted YAML string, e.g.
  `ADDITIONAL_CONFIG: '{"consent_expire_in_mins":20160}'`.

## Install
* Review `values.yaml`, including `onboarding.propertiesOverride`.
* Run `./install.sh`.
```
./install.sh
```
* During the execution of `install.sh`, a prompt asks whether the server has a public domain and a valid SSL certificate.
  Select `n` only in development environments with self-signed certificates.

## Delete
```
./delete.sh
```
* To re-run onboarding, delete the onboarder helm release using `./delete.sh` and run `./install.sh` again.

# Troubleshootings
* Once the onboarder job is completed, a detailed `html report` is prepared and stored in the provided S3 bucket / NFS directory.
* Once the onboarder helm installation is completed, please check the reports to confirm successful onboarding.

### Commonly found issues

 1. KER-ATH-401: Authentication Failed

    Resolution: You need to provide correct secretkey for mosip-pms-client.

 2. Certificate dates are not valid

    Resolution: Check with admin regarding adding grace period in configuration.
