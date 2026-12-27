#!/usr/bin/env python3
"""Adds the tracing, API-docs and test dependencies to each service's pom.xml.

Run it once from the repository root:   python scripts/add-dependencies.py
It only inserts a dependency when its artifactId is not already in the pom,
so running it twice is safe.
"""
from pathlib import Path

def dep(group, artifact, version=None, scope=None):
    return artifact, (group, artifact, version, scope)


def render(spec, indent, unit):
    group, artifact, version, scope = spec
    inner = indent + unit
    lines = [f"{indent}<dependency>", f"{inner}<groupId>{group}</groupId>", f"{inner}<artifactId>{artifact}</artifactId>"]
    if version:
        lines.append(f"{inner}<version>{version}</version>")
    if scope:
        lines.append(f"{inner}<scope>{scope}</scope>")
    lines.append(f"{indent}</dependency>")
    return "\n".join(lines)


def find_project_dependencies_end(text):
    """Position of the </dependencies> that closes the project's own dependency list
    (not the one inside <dependencyManagement>, and not one inside a plugin)."""
    managed_start = text.find("<dependencyManagement>")
    managed_end = text.find("</dependencyManagement>")
    build_start = text.find("<build>")
    limit = build_start if build_start != -1 else len(text)
    position = text.find("</dependencies>")
    found = -1
    while position != -1 and position < limit:
        inside_managed = managed_start != -1 and managed_start < position < managed_end
        if not inside_managed:
            found = position
        position = text.find("</dependencies>", position + 1)
    return found


OTEL = dep("org.springframework.boot", "spring-boot-starter-opentelemetry")
JDBC = dep("net.ttddyy.observation", "datasource-micrometer-spring-boot", "2.3.1")
RESTCLIENT = dep("org.springframework.boot", "spring-boot-starter-restclient")
DOCS_MVC = dep("org.springdoc", "springdoc-openapi-starter-webmvc-ui", "3.2.0")
DOCS_FLUX = dep("org.springdoc", "springdoc-openapi-starter-webflux-ui", "3.2.0")
H2 = dep("com.h2database", "h2", scope="test")

PLAN = {
    "api-gateway": [OTEL, DOCS_FLUX],
    "auth-user-service": [OTEL, JDBC, DOCS_MVC, H2],
    "menu-inventory-service": [OTEL, JDBC, DOCS_MVC, H2],
    "order-service": [OTEL, JDBC, RESTCLIENT, DOCS_MVC],
    "ai-service": [OTEL, RESTCLIENT, DOCS_MVC],
}

for service, deps in PLAN.items():
    pom = Path(service) / "pom.xml"
    if not pom.exists():
        print(f"skip   {service}: pom.xml not found")
        continue
    raw = pom.read_bytes().decode("utf-8")
    newline = "\r\n" if "\r\n" in raw else "\n"
    text = raw.replace("\r\n", "\n")
    added = []
    close = find_project_dependencies_end(text)
    if close == -1:
        print(f"error  {service}: no project-level </dependencies> found")
        continue
    for artifact, spec in deps:
        if f"<artifactId>{artifact}</artifactId>" in text:
            continue
        close = find_project_dependencies_end(text)
        line_start = text.rfind("\n", 0, close) + 1
        closing_indent = text[line_start:close]
        unit = "\t" if "\t" in closing_indent else "    "
        block = render(spec, closing_indent + unit, unit)
        text = text[:line_start] + block + "\n" + text[line_start:]
        added.append(artifact)
    pom.write_bytes(text.replace("\n", newline).encode("utf-8"))
    print(f"ok     {service}: added {', '.join(added) if added else 'nothing (already present)'}")
