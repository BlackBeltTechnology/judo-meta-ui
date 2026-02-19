# Development Version and Branch Handling

## Branches

Versioning policy of JUDO NG modules is based on GitFlow: https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow

Branches:

- **develop**: development branch containing latest development sources of the last active version
- **feature/JNG-NUMBER_short_summary**: feature branches based on **develop**, containing sources of new features for the last active version
- **(release/)1_0_beta1**: release branches of 1.0-beta1 (release/ prefix is reserved for CI)
- **bugfix/JNG-NUMBER_short_summary**, **support/JNG-NUMBER_short_summary**: bugfix and support branches based on release branches, must be applied to release and development branches of newer versions too
- **master**: contains latest released sources of the last active version

```mermaid
gitGraph
    commit id: "init"
    branch develop
    checkout develop
    commit id: "dev-1"
    branch feature/JNG-2
    commit id: "feat2-1"
    commit id: "feat2-2"
    checkout develop
    merge feature/JNG-2 id: "merge-feat2"
    branch feature/JNG-1
    commit id: "feat1-1"
    commit id: "feat1-2"
    commit id: "feat1-3"
    checkout develop
    merge feature/JNG-1 id: "merge-feat1"
    branch feature/JNG-3
    commit id: "feat3-1"
    commit id: "feat3-2"
    checkout develop
    merge feature/JNG-3 id: "merge-feat3"
    branch release/1.0-beta1
    commit id: "rc1-1"
    branch bugfix/JNG-4
    commit id: "bug4-1"
    commit id: "bug4-2"
    checkout release/1.0-beta1
    merge bugfix/JNG-4 id: "merge-bug4"
    checkout develop
    merge release/1.0-beta1 id: "merge-rc1"
    checkout develop
    branch release/1.0-beta2
    commit id: "rc2-1"
    branch support/JNG-5
    commit id: "sup5-1"
    commit id: "sup5-2"
    checkout release/1.0-beta2
    merge support/JNG-5 id: "merge-sup5"
    commit id: "rc2-final"
    checkout main
    merge release/1.0-beta2 id: "release-1.0"
    branch hotfix/JNG-6
    commit id: "hot6-1"
    checkout main
    merge hotfix/JNG-6 id: "merge-hot6"
    checkout develop
    merge main id: "merge-hotfix-to-dev"
```

## Version Numbers

Version numbers are increased using semantic versioning:

- Do not change version numbers on starting `feature/` branches
- 2nd number in version of **develop** branch is increased when a release branch is started
- Do not change version numbers on `bugfix/` branches - these are applied on release branches during testing before releasing (merging to master)
- 3rd number in version of `support/` branches is increased when started - used to support a previous release including new (minor) changes; `support/` branches are merged back to release branch when update is released (without merging changes to master)
- 4th number in version of `hotfix/` branches is increased when started (applied on both release and master branches)

## GitHub Action Flows

### build.yml

```mermaid
flowchart TD
    A["<b>when</b><br/>push on <b>develop</b> branch<br/>or<br/>pull request on <b>develop</b>, <b>master</b>,<br/><b>increment/*</b>, <b>release/*</b> branch"]
    A --> B{Commit or PR base branch?}
    B -->|master, release/*| C["Set <b>version</b><br/>from project pom.xml<br/>(version without '-SNAPSHOT')"]
    B -->|develop, increment/*| D["Set version<br/><b>major.minor.qualifier.date_commitId_branchName</b><br/>from project pom.xml<br/>(version without '-SNAPSHOT')"]
    C --> E[Build and deploy to Nexus]
    D --> E
    E --> F["Create git tag <b>v&lt;version&gt;</b>"]
    F --> G{PR or commit base branch?}
    G -->|increment/*, release/*| H["Create tag <b>merge-pr/&lt;version&gt;</b>"]
    H --> I["<b>trigger merge-pr-tagged.yml</b>"]
    G -->|develop| J[Build change log]
    J --> K["Create <b>GitHub release</b><br/>(prerelease) with change log"]
    G -->|other| L[End]
    I --> L
    K --> L
```

### merge-pr-tagged.yml

```mermaid
flowchart TD
    A["<b>when</b><br/>push on <b>merge-pr/*</b> tag"]
    A --> B["Get &lt;version&gt; from tag name"]
    B --> C{"Check &lt;version&gt; format"}
    C -->|major.minor.qualifier| D[Merge pull request to <b>master</b>]
    D --> E["<b>trigger create-release-on-master.yml</b>"]
    C -->|other| F[Squash pull request to <b>develop</b>]
    F --> G["<b>trigger build.yml</b>"]
    E --> H["Delete tag <b>merge-pr/&lt;version&gt;</b>"]
    G --> H
    H --> I[End]
```

### create-release-on-master.yml

```mermaid
flowchart TD
    A["<b>when</b><br/>push on <b>master</b> branch"]
    A --> B["Get &lt;version&gt; from tag name"]
    B --> C[Build change log]
    C --> D["Create <b>GitHub release</b> (latest)<br/>with change log"]
    D --> E[End]
```

### release.yml

```mermaid
flowchart TD
    A["<b>when</b><br/>manually triggered with <b>given version</b><br/>which is <b>'auto'</b> or any<br/><b>major.minor.qualifier</b> form"]
    A --> B{"given version is?"}
    B -->|'auto'| C["Set <b>release version</b><br/>from project pom.xml<br/>(version without '-SNAPSHOT')"]
    B -->|other| D["Set <b>release version</b><br/>to given version"]
    C --> E["Set <b>next version</b> to<br/>release version's qualifier + 1"]
    D --> E
    E --> F["Create PR on <b>master</b><br/>with release version"]
    F --> G["<b>trigger build.yml</b>"]
    F --> H["Create PR on <b>develop</b><br/>with next version"]
    H --> I["<b>trigger build.yml</b>"]
    G --> J[End]
    I --> J
```

## How to Develop

For issue tracking we use [JIRA](https://blackbelt.atlassian.net/jira/dashboards). Golden rule:

> **There is no commit without a ticket number**

Every pull request or commit must include `JNG-xxx` in the commit message.
