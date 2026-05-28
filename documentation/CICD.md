# CI/CD Azure Pipeline Setup

## Overview
The main pipeline YAML file is located in `azure-pipelines.yml`. The pipeline consists of three stages:
- **Verification**
- **Assemble**
- **Publish**

These stages are defined in separate YAML files within the `azure-templates` folder.

## Prerequisites
To run the pipeline, follow these steps:

1. **Upload the Signing Key File**
    - Upload the signing key file as an Azure Pipeline secure file.
    - Name the file **`androidKeystore`**.

2. **Create a Variable Group**
    - Name the variable group **`Pipeline-Secrets`**.
    - Add the following key-value pairs:

```plaintext
AndroidSDK = C:/Android
firebase_token = <the generated firebase token>
key_alias = <the signing key's alias>
key_password = <the signing key's password>
keystore_password = <the signing key's keystore password>
mavenRepoUrl = https://repo1.maven.org/maven2/org/robolectric/android-all-instrumented
robolectricDir = C:/AzureAgent/_work/_tool/robolectric-jars/preinstrumented
robolectricVersions = 15-robolectric-12650502-i7, 14-robolectric-10818077-i4, 13-robolectric-9030017-i4,
12.1-robolectric-8229987-i4, 12-robolectric-7732740-i4, 11-robolectric-6757853-i4,
10-robolectric-5803371-i4, 9-robolectric-4913185-2-i4, 8.1.0-robolectric-4611349-i4,
8.0.0_r4-robolectric-r1-i4, 7.1.0_r7-robolectric-r1-i4, 6.0.1_r3-robolectric-r1-i4,
5.1.1_r9-robolectric-r2-i4, 5.0.2_r3-robolectric-r0-i4, 4.4_r1-robolectric-r2-i4
TeamsWebhookURL = https://4dsoft.webhook.office.com/webhookb2/13ba40c2-7379-4feb-95ab-98650894eecf@1459f823-7d6a-405e-8a76-a49fb44ad240/IncomingWebhook/a1b150b6b4ea45738ceafe9473add7d7/d3ec716b-4e18-4e4a-8e30-a9f12a71cbd5/V2vJwUG9UEi_CtDf4JOgMemxTvrY2sSik5s3exFmYeB1Q1
```

## Additional Notes
The variables `robolectricDir`, `robolectricVersions`, and `mavenRepoUrl` are required because the pipeline runs as a Windows network service. This setup is necessary to bypass permission issues encountered with the unit test Gradle task.


