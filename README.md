# Getting Started

### Reference Documentation
For further reference, please consider the following sections:

* [Official Gradle documentation](https://docs.gradle.org)
* [Spring Boot Gradle Plugin Reference Guide](https://docs.spring.io/spring-boot/3.5.5/gradle-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/3.5.5/gradle-plugin/packaging-oci-image.html)
* [Spring Web](https://docs.spring.io/spring-boot/3.5.5/reference/web/servlet.html)

### Guides
The following guides illustrate how to use some features concretely:

* [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
* [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
* [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)

### Additional Links
These additional references should also help you:

* [Gradle Build Scans – insights for your project's build](https://scans.gradle.com#gradle)


## Run tests

`./gradlew test`

## Copilot Agents Setup

This repository contains custom Copilot agents that can review specifications from different perspectives:
- **database-expert** - Database Engineer perspective
- **product-expert** - Product Manager perspective
- **developer-expert** - Senior Software Engineer perspective

### One-time Setup

Run the setup script to install agents globally:

```bash
bash ./.github/scripts/setup.sh
```

This copies the agent definitions to `~/.copilot/agents/` making them available for the `copilot` CLI.

### Running Agents

Use the provided run scripts with proper MCP tool permissions:

```bash
./scripts/run-database-expert.sh -p "Review PR #123"
./scripts/run-product-expert.sh -p "Analyze specs in /specs/"
./scripts/run-developer-expert.sh -p "Check implementation requirements"
```

Or run directly with `--allow-tool`:

```bash
copilot --agent database-expert --allow-tool 'database-expert-github-gateway' -p "Your prompt"
copilot --agent product-expert --allow-tool 'product-expert-github-gateway' -p "Your prompt"
copilot --agent developer-expert --allow-tool 'developer-expert-github-gateway' -p "Your prompt"
```
