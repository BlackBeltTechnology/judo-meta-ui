# CI/CD Flow — Development Version and Branch Handling

This document describes the branching strategy, version numbering, and GitHub Actions CI/CD pipeline for the judo-meta-ui project.

## Branching Strategy (GitFlow)

The project follows a GitFlow-based branching model. All branches are protected by CI — every push triggers a build, and releases are automated through GitHub Actions workflows.

```mermaid
gitGraph
    commit id: "initial"
    branch develop
    checkout develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1 id: "merge-feat-1"
    branch feature/JNG-2
    commit id: "feat-3"
    checkout develop
    merge feature/JNG-2 id: "merge-feat-2"
    branch release/1.0-beta1
    commit id: "rc-1"
    branch bugfix/JNG-4
    commit id: "fix-1"
    checkout release/1.0-beta1
    merge bugfix/JNG-4 id: "merge-fix"
    checkout develop
    merge release/1.0-beta1 id: "merge-release"
    checkout master
    merge release/1.0-beta1 id: "release-1.0"
```

### Branch Types

| Branch | Base | Purpose | Merges Into |
|--------|------|---------|-------------|
| `develop` | — | Latest development sources of the active version | — |
| `feature/JNG-xxx_summary` | `develop` | New features for the active version | `develop` |
| `release/x.y-betaN` | `develop` | Release candidate stabilization | `master` + `develop` |
| `bugfix/JNG-xxx_summary` | `release/*` | Fixes during release testing | `release/*` (then cascades to `develop`) |
| `support/JNG-xxx_summary` | `release/*` | Minor changes for a previous release | `release/*` |
| `hotfix/JNG-xxx_summary` | `master` | Urgent fixes to production | `master` + `develop` |
| `master` | — | Latest released sources | — |

## Version Numbers

Version numbers follow semantic versioning with branch-specific rules:

| Event | Version Change | Example |
|-------|---------------|---------|
| Start `feature/*` branch | No change | stays `1.1.0-SNAPSHOT` |
| Start `release/*` branch | Bump 2nd number on `develop` | `develop` becomes `1.2.0-SNAPSHOT` |
| Start `bugfix/*` branch | No change | stays at release version |
| Start `support/*` branch | Bump 3rd number | `1.0.1` |
| Start `hotfix/*` branch | Bump 4th number | `1.0.0.1` |

### CI Version Format

| Branch Type | Version Format | Example |
|-------------|---------------|---------|
| `develop`, `increment/*` | `major.minor.qualifier.YYYYMMDD_HHmmss_commitId_branchName` | `1.1.0.20260125_143510_abc123_develop` |
| `release/*`, `master` | `major.minor.qualifier` (no SNAPSHOT) | `1.1.0` |

## GitHub Actions Workflows

The CI pipeline is composed of several interconnected workflows that trigger each other.

### build.yml — Main Build Pipeline

```mermaid
flowchart TD
    trigger["Push on develop<br/>or PR on develop / master /<br/>increment/* / release/*"]

    trigger --> check{"Base branch?"}

    check -->|"master, release/*"| release_ver["Set version from pom.xml<br/>(without -SNAPSHOT)"]
    check -->|"develop, increment/*"| dev_ver["Set version as<br/>major.minor.qual.date_commitId_branch"]

    release_ver --> build["Build and deploy to Nexus"]
    dev_ver --> build

    build --> tag["Create git tag<br/>v&lt;version&gt;"]

    tag --> check2{"Branch type?"}

    check2 -->|"increment/*, release/*"| merge_tag["Create tag<br/>merge-pr/&lt;version&gt;"]
    merge_tag --> trigger_merge["Trigger merge-pr-tagged.yml"]

    check2 -->|"develop"| changelog["Build changelog"]
    changelog --> gh_release["Create GitHub release<br/>(prerelease)"]
```

### merge-pr-tagged.yml — PR Merge Automation

```mermaid
flowchart TD
    trigger["Push on merge-pr/* tag"]

    trigger --> get_ver["Get version from tag name"]
    get_ver --> check{"Version format?"}

    check -->|"major.minor.qualifier<br/>(release format)"| merge_master["Merge PR to master"]
    merge_master --> trigger_release["Trigger create-release-on-master.yml"]

    check -->|"Other format<br/>(development)"| squash_develop["Squash PR to develop"]
    squash_develop --> trigger_build["Trigger build.yml"]

    merge_master --> cleanup["Delete merge-pr/* tag"]
    squash_develop --> cleanup
```

### release.yml — Manual Release Trigger

```mermaid
flowchart TD
    trigger["Manually triggered<br/>with version parameter"]

    trigger --> check{"Given version?"}

    check -->|"'auto'"| auto["Set release version<br/>from pom.xml (no -SNAPSHOT)"]
    check -->|"specific version"| manual["Set release version<br/>to given value"]

    auto --> next["Set next version =<br/>release qualifier + 1"]
    manual --> next

    next --> pr_master["Create PR on master<br/>with release version"]
    pr_master --> build1["Trigger build.yml"]

    next --> pr_develop["Create PR on develop<br/>with next version"]
    pr_develop --> build2["Trigger build.yml"]
```

### create-release-on-master.yml — Production Release

```mermaid
flowchart TD
    trigger["Push on master branch"]
    trigger --> get_ver["Get version from tag"]
    get_ver --> changelog["Build changelog"]
    changelog --> release["Create GitHub release<br/>(latest)"]
```

### Workflow Interaction

```mermaid
graph LR
    release_yml["release.yml<br/><i>manual trigger</i>"]
    build_yml["build.yml<br/><i>main pipeline</i>"]
    merge_pr["merge-pr-tagged.yml<br/><i>PR automation</i>"]
    create_release["create-release-on-master.yml<br/><i>production release</i>"]

    release_yml -->|"creates PRs"| build_yml
    build_yml -->|"creates merge-pr tag"| merge_pr
    merge_pr -->|"merges to master"| create_release
    merge_pr -->|"squashes to develop"| build_yml
```

## Development Rules

> **Important:** There is no commit without a ticket number. Every pull request or commit must include `JNG-xxx` in the message.

Issue tracking is done in [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
