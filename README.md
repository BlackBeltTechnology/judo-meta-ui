# Judo Meta UI

UI metamodel for JUDO platform.

It acts as an Eclipse plugin with features and sites, can be used standalone and in standard OSGi (without Eclipse).

## Modules

- **model** - Eclipse plugin. Contains the metamodel (`ui.ecore`) and Ecore-generated Java classes. Builders and Helpers are added with MWE2 workflow.

- **model-test** - Unit tests for metamodel validation and loading.

- **generator-engine** - Handlebars-based code generator engine with parallel template processing, Spring EL expressions, and checksum-based regeneration.

- **generator-maven-plugin** - Maven plugin wrapping the generator engine with goals: generate, checksum, clean, reset-checksum, synchronize-gitignore.

- **generator-maven-plugin-test** - Integration tests for the Maven plugin.

- **osgi** - OSGi bundle. Repackages model and adds extra information/services for use in transformation pipelines on other platforms.

- **feature** - Eclipse feature repository - for Eclipse installation.

- **site** - Eclipse Update Site - all built versions compiled as an update site. The site definitions contain the required referenced repositories with required plugins.

## Version Policy

Two worlds collide in this project. Maven and Eclipse have different views about versions. While Maven uses SNAPSHOT versions, Eclipse uses `.qualifier` in the qualifier part of the semantic version.

This means: `1.0.0.qualifier` is equivalent to Maven `1.0.0-SNAPSHOT`.

To address this, the Tycho versions plugin is used to replace qualifier and Maven versions with a technical version in every build.

## CI Build

All built artifacts are tagged in git:

https://github.com/BlackBeltTechnology/judo-meta-ui/releases

You can download the ZIP release of the site and add it to Eclipse, or add the P2 Update site URL directly via "Install New Software".

When a commit arrives, the base part of the version is used along with the current branch name and commit number. This helps determine which branch was used to build.

For example: When the version in pom.xml is `1.0.1-SNAPSHOT` and the branch name is `develop` and it is the 40th commit on the branch, the version number will be `1.0.1.develop_40`.

The CI sets the pom versions and Eclipse versions before the build.

## Installation

On Eclipse, the P2 site can be installed. Use "Install New Software" and add the URL of the site listed on GitHub or the uncompressed ZIP folder. It contains the metamodel and UI provided for the default editor.

## Compilation

### Import Project in Eclipse

The following plugins must be installed:
- m2e
- Epsilon
- Modeling tools

Or you can use the prebuilt Judo Eclipse.

### Compilation in Maven

Minimum required Maven version is 3.9.4.

```bash
mvn clean install
```

If no Maven is installed, the Maven wrapper can be used:

```bash
./mvnw clean install
```

Maven uses Tycho to perform the Eclipse build.

### Maven Settings

There are references to non-public artifacts, so the BlackBelt Nexus repository must be defined. The recommended way is:

```xml
<servers>
    <server>
        <id>blackbelt-nexus-mirror</id>
        <username>${env.BLACKBELT_NEXUS_USERNAME}</username>
        <password>${env.BLACKBELT_NEXUS_PASSWORD}</password>
    </server>
</servers>

<mirrors>
    <mirror>
        <id>blackbelt-nexus-mirror</id>
        <name>blackbelt-nexus-mirror</name>
        <url>https://nexus.blackbelt.cloud/repository/maven</url>
        <mirrorOf>central</mirrorOf>
    </mirror>
</mirrors>
```

### Maven Profiles

For CI and release functions there are predefined profiles:

- **modules** - Activated by default. Contains all submodules. When disabled, Maven runs only in the parent (e.g. for `release-p2-blackbelt` and `release-github` profiles).

- **sign-artifacts** - When activated, GPG signs all artifacts. Requires the following in Maven's `settings.xml`:

  ```xml
  <server>
      <id>[GPG_KEYNAME]</id>
      <passphrase>[GPG_PASSPHRASE]</passphrase>
  </server>
  ```

- **release-dummy** - For test deployments, deploys artifacts to the `/tmp` directory.

- **release-judong** - Releases Maven artifacts to judong-nexus-distribution. Credentials must be defined in `settings.xml`:

  ```xml
  <server>
      <id>judong-nexus-distribution</id>
      <username>${BLACKBELT_NEXUS_USERNAME}</username>
      <password>${BLACKBELT_NEXUS_PASSWORD}</password>
  </server>
  ```

- **release-central** - Release to central repository. Requires `sign-artifacts` and keys for central release:

  ```xml
  <server>
      <id>ossrh</id>
      <username>${SONATYPE_USERNAME}</username>
      <password>${SONATYPE_PASSWORD}</password>
  </server>
  ```

  ```xml
  <profile>
      <id>ossrh</id>
      <activation>
          <activeByDefault>true</activeByDefault>
      </activation>
      <properties>
          <gpg.keyname>${GPG_KEYNAME}</gpg.keyname>
          <gpg.executable>${GPG_EXECUTABLE}</gpg.executable>
          <gpg.passphrase>${GPG_PASSPHRASE}</gpg.passphrase>
      </properties>
  </profile>
  ```

### Code Generation in Eclipse

To run code generation inside Eclipse, run as MWE2 Workflow:

`hu.blackbelt.judo.meta.ui.model` project `src/workflow/generateModel.mwe2`

The XTend, XText, MWE and MWE2 features must be installed.

## Generate PGP Keys

In this example we use Docker to keep the system clean. Official Sonatype documentation: https://central.sonatype.org/pages/working-with-pgp-signatures.html

```bash
docker run -it maven:3.5.4-jdk-8 /bin/bash
```

Generate keys (interactive command):

```bash
gpg --gen-key
```

Check keys:

```bash
gpg --list-keys
```

Add keys to a PGP keyserver:

```bash
gpg --keyserver hkp://keyserver.ubuntu.com --send-keys <FINGERPRINT>
```

Export Secret Key (used as `$GPG_KEYS_SECRETKEYS`):

```bash
gpg -a --export-secret-keys <EMAIL> | base64 -w 0
```

Export Owner Trust Key (used as `$KEYS_OWNERTRUST`):

```bash
gpg --export-ownertrust | base64 -w 0
```

## Import PGP Keys

GnuPG version >= 2.1 utils must be installed. Make sure `GPG_TTY` is set correctly:

```bash
export GPG_TTY=$(tty)
echo "$GPG_KEYS_SECRETKEYS" | base64 --decode | gpg --import --batch
echo "$KEYS_OWNERTRUST" | base64 --decode | gpg --import-ownertrust
```

## Release

The release is made by CI. Every commit produces a version based on the branch name. If a version is OK to release, there is a CI step to RELEASE. It builds the version without SNAPSHOT and then increases the minor number. While a release is running, all commits must be paused.

## Troubleshooting

### Run JUnit Tests in Eclipse

There is a problem with Eclipse and Tycho. The classpath does not contain JUnit.

```xml
<classpathentry kind="con" path="org.eclipse.jdt.junit.JUNIT_CONTAINER/5"/>
```

As a workaround, `Required-Bundle` is added to the Manifest (not the Tycho recommended way).

See: https://bugs.eclipse.org/bugs/show_bug.cgi?id=534587

### Problem with Lombok

Tycho does not support Lombok generation directly as mentioned in https://github.com/rzwitserloot/lombok/issues/285. Lombok is not used in Eclipse projects; all codes are generated.

### Problems with Tycho

Tycho 1.4.0 or below does not handle repository references inside site definitions, so all referenced plugin sites must be added manually.

See: https://bugs.eclipse.org/bugs/show_bug.cgi?id=453708
