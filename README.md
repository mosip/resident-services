[![Maven Package upon a push](https://github.com/mosip/resident-services/actions/workflows/push-trigger.yml/badge.svg?branch=release-1.3.x)](https://github.com/mosip/resident-services/actions/workflows/push-trigger.yml)  
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=mosip_resident-services&id=mosip_resident-services&branch=release-1.3.x&metric=alert_status)](https://sonarcloud.io/dashboard?id=mosip_resident-services&branch=release-1.3.0)

# MOSIP Resident Services

## Overview

Resident Services offer a set of self-service capabilities accessible through the online Resident Portal. This portal allows residents to manage and interact with their Unique Identification Number (UIN) and Virtual ID (VID). Through the platform, residents can perform identity-related operations, access credentials, and raise service requests or concerns.

It exposes a set of APIs consumed by **[Resident UI](https://github.com/mosip/resident-ui/)**

## Services

The Resident module contains the following services:

- **[Resident Service](./resident/resident-service)** - Core Resident service.


## Database

Before starting the local setup, execute the required SQL scripts to initialize the database.

- **Fresh install:** scripts are available in [db_scripts/mosip_resident](db_scripts/mosip_resident). Update `deploy.properties` and run:
  ```text
  cd db_scripts/mosip_resident
  bash deploy.sh deploy.properties
  ```
- **Upgrade of an existing database:** scripts are available in [db_upgrade_scripts/mosip_resident](db_upgrade_scripts/mosip_resident). Update `upgrade.properties` and run:
  ```text
  cd db_upgrade_scripts/mosip_resident
  bash upgrade.sh upgrade.properties
  ```

## Local Setup

The project can be set up in two ways:

1. [Local Setup (for Development or Contribution)](#local-setup-for-development-or-contribution)
2. [Local Setup with Docker (Easy Setup for Demos)](#local-setup-with-docker-easy-setup-for-demos)


### Prerequisites

Install or configure the following:

- **JDK**: 21.0.3
- **Maven**: 3.9.6
- **Docker**: Latest stable version
- **PostgreSQL**: 16.0
- **Keycloak**: [Check here](https://github.com/mosip/keycloak/tree/master)

### Configuration

- Resident module uses the following configuration files that are accessible in this [repository](https://github.com/mosip/mosip-config/tree/master).
  Please refer to the required released tagged version for configuration.
  - [application-default.properties](https://github.com/mosip/mosip-config/blob/master/application-default.properties) : Contains common configurations which are required across MOSIP modules. 
  - [resident-default.properties](https://github.com/mosip/mosip-config/blob/master/resident-default.properties) : Contains configurations required or to be overridden for resident module.

#### Required Configuration Properties

The following properties must be configured with your environment-specific values before deployment:

**Database Configuration:**
- mosip.resident.database.hostname - Database hostname (default: postgres-postgresql.postgres)
- mosip.resident.database.port - Database port (default: 5432)
- db.dbuser.password - Database user password (passed as environment variable)

**IAM/Keycloak Configuration:**
- keycloak.internal.url - Internal Keycloak URL (passed as environment variable)
- keycloak.external.url - External Keycloak URL (passed as environment variable)
- mosip.resident.client.secret - Resident client secret for Keycloak (passed as environment variable)
- mosip.keycloak.issuerUrl - Keycloak issuer URL

**Service URLs:**
- mosip.kernel.authmanager.url - Auth manager service URL
- mosip.kernel.keymanager.url - Key manager service URL
- mosip.kernel.masterdata.url - Masterdata service URL
- mosip.kernel.notification.url - Notification service URL
- mosip.regproc.status.service.url - Registration processor status service URL
- mosip.regproc.transaction.service.url - Registration processor transaction service URL
- mosip.packet.receiver.url - Packet receiver service URL
- mosip.idrepo.identity.url - ID repository identity service URL
- mosip.ida.internal.url - IDA internal service URL
- mosip.idrepo.credrequest.generator.url - Credential request generator service URL
- mosip.idrepo.credential.service.url - Credential service URL
- mosip.idrepo.vid.url - ID repository VID service URL
- mosip.pms.partnermanager.url - Partner manager service URL
- mosip.resident.url - Resident service URL
- mosip.kernel.syncdata.url - Sync data service URL
- mosip.digitalcard.service.url - Digital card service URL
- mosip.kernel.ridgenerator.url - RID generator service URL
- mosip.kernel.otpmanager.url - OTP manager service URL
- mosip.kernel.auditmanager.url - Audit manager service URL
- mosip.api.internal.url - Internal API base URL
- mosip.api.public.url - Public API base URL

**Security Configuration:**
- mosip.security.csrf-enable - Enable CSRF protection (default: false)
- mosip.security.secure-cookie - Enable secure cookies (default: false)

## Installation

### Local Setup (for Development or Contribution)

1. Make sure a config server is running and serving the configuration files mentioned in the [Configuration](#configuration) section, with the properties replaced by your own values (e.g., DB credentials, IAM credentials, URLs).
   For detailed developer setup instructions, refer to the [Resident Services Developer Guide](https://docs.mosip.io/1.2.0/id-lifecycle-management/identity-management/resident-services/develop/resident-services-developer-guide).

2. Clone the repository:

```text
git clone https://github.com/mosip/resident-services.git
cd resident-services/resident
```

3. Build the project:

```text
mvn clean install -Dmaven.javadoc.skip=true -Dgpg.skip=true
```

4. Start the application:
    - Click the Run button in your IDE, or
    - Run via command (replace the placeholders with your config server details):
   ```text
   java -Dspring.cloud.config.uri=<config-server-url> \
        -Dspring.cloud.config.label=<config-branch> \
        -Dspring.profiles.active=<profile> \
        -jar resident-service/target/resident-service-<version>.jar
   ```
5. Verify Swagger is accessible at: http://localhost:8099/resident/v1/swagger-ui/index.html

### Local Setup with Docker (Easy Setup for Demos)

#### Option 1: Pull from Docker Hub

Recommended for users who want a quick, ready-to-use setup — testers, students, and external users.

Pull the pre-built image from Docker Hub using the following command:

```text
docker pull mosipid/resident-service:1.3.2
```

#### Option 2: Build Docker Image Locally

Recommended for contributors or developers who want to modify or build the service from source.

1. Clone and build the project:

```text
git clone https://github.com/mosip/resident-services.git
cd resident-services/resident
mvn clean install -Dmaven.javadoc.skip=true -Dgpg.skip=true
```

2. Build the Docker image from the [resident-service](resident/resident-service) directory:

```text
cd resident-service
docker build -t resident-service .
```

#### Running the Service

Start the service using Docker, passing the config server details (use `mosipid/resident-service:1.3.2` as the image if pulled from Docker Hub):

```text
docker run -d -p 8099:8099 --name resident-service \
  -e spring_config_url_env=<config-server-url> \
  -e spring_config_label_env=<config-branch> \
  -e active_profile_env=<profile> \
  resident-service
```

#### Verify Installation

Check that the container is running:

```text
docker ps
```

Access the service at http://localhost:8099/resident/v1/swagger-ui/index.html.

## Deployment

### Kubernetes

Resident services are deployed on a Kubernetes cluster using the Helm chart and install scripts available in this repository.
For setting up the cluster and the dependent MOSIP modules, refer to the [Sandbox Deployment Guide](https://docs.mosip.io/1.2.0/deploymentnew/v3-installation).

| Folder | Purpose |
|--------|---------|
| [helm/resident](helm/resident) | Helm chart for the Resident service. |
| [deploy/resident](deploy/resident) | Install, restart and delete scripts for the Resident service. |
| [partner-onboarder](partner-onboarder) | Onboards the Resident OIDC partner (OIDC client used by the Resident portal to log in via eSignet) and updates the client id in config-server. |
| [deploy/resident-apitestrig](deploy/resident-apitestrig) | Install and delete scripts for the Resident API test rig. |

Deployment order:
1. Initialize the database using [db_scripts/mosip_resident](db_scripts/mosip_resident).
2. Install the Resident service using [deploy/resident](deploy/resident).
3. Once eSignet is deployed, onboard the Resident OIDC partner using [partner-onboarder](partner-onboarder).
4. Optionally, install the API test rig using [deploy/resident-apitestrig](deploy/resident-apitestrig).

## Usage

### Resident UI

For the complete Resident UI implementation and usage instructions, refer to the [Resident UI](https://github.com/mosip/resident-ui/).

## Documentation

### API Documentation:

- **Swagger:** available on a running instance at `http://<host>:8099/resident/v1/swagger-ui/index.html`.
- **Stoplight:** API endpoints and mock server details are available [here](https://mosip.stoplight.io/docs/resident/bb7qdoshx4zlt-registration-process-workflow-callback-api).
- **API specs:** available in the [api-docs](api-docs) directory.

### Product Documentation

To learn more about resident service from a functional perspective and use case scenarios, refer to our main documentation: [Click here](https://docs.mosip.io/1.2.0/modules/resident-services).

## Testing

Automated functional tests are available in the [api-test](api-test) directory. To run them on a Kubernetes cluster, use [deploy/resident-apitestrig](deploy/resident-apitestrig).

## Contribution & Community

- To learn how you can contribute code to this application, refer to the [MOSIP Community Guide](https://docs.mosip.io/1.2.0/community).
- If you have questions or encounter issues, visit the [MOSIP Community](https://community.mosip.io/) for support.
- For any GitHub issues: [Report here](https://github.com/mosip/resident-services/issues)

## License
This project is licensed under the terms of [Mozilla Public License 2.0](LICENSE).