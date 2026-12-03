# aas-templating-engine

A small expression language and evaluation engine for creating Asset Administration Shell (AAS)-based Digital Twin (DT) and Digital Product Passport (DPP) instances from AAS data.

Template expressions resolve values from AAS submodels (`this`, `process`, `batch`, `dpp`), invoke services, and combine everything with arithmetic, comparison, and built-in functions. The parser is generated with [CongoCC](https://www.congocc.org/); evaluation runs against a FA³ST service via an `EvaluationContext`.

## Usage

Normally, this will be used as a library in something like a submodel template processor.

The artifact is published to [GitHub Packages](https://github.com/bi0SpaCE/batch-dt-creator/pkgs/maven/batch-dt-creator). To use it in another Maven project, add the repository to your `pom.xml`:

```xml
<repositories>
	<repository>
		<id>github</id>
		<url>https://maven.pkg.github.com/bi0SpaCE/common-aas-templating-engine</url>
	</repository>
</repositories>
```

GitHub Packages requires authentication, even for public packages. Create a [personal access token](https://github.com/settings/tokens) with the `read:packages` scope and add the credentials to the `<servers>` section of your `~/.m2/settings.xml` (the server `id` must match the repository `id` above):

```xml
<servers>
	<server>
		<id>github</id>
		<username>YOUR_GITHUB_USERNAME</username>
		<password>YOUR_PERSONAL_ACCESS_TOKEN</password>
	</server>
</servers>
```

Then add the dependency to your project:

```xml
<dependency>
	<groupId>eu.bi0space</groupId>
	<artifactId>common-aas-templating-engine</artifactId>
	<version>1.0.0-SNAPSHOT</version>
</dependency>
```

To build:

```bash
mvn clean install
```

Evaluate an expression against process, batch, and DPP submodels:

```java
EvaluationContext context = new EvaluationContextImpl(
		new DppContext(processSubmodel, batchSubmodel, dppSubmodel), faaastService);

TemplatingEngine engine = new TemplatingEngine(context);

Value result = engine.evaluate("${process:MachineData.Temperature#value} * 1.8 + 32");
```

## Template Expressions

| Expression | Result |
| --- | --- |
| `42` | Integer constant |
| `'Hello World'` | String constant |
| `2 + 3 * 4` | Arithmetic with precedence (14) |
| `25 > 20 & 25 < 30` | Boolean logic (true) |
| `120 > 100 ? 'Heiß' : 'Normal'` | Ternary ('Heiß') |
| `${process:thus.one.idshort#value}` | Reference into the process submodel |
| `${service:weatherApi(city='Berlin'):temperature#value}` | Service call with named argument |
| `YEAR('2026-07-30T11:17:18')` | Date/time extraction (2026) |
| `MAX(1, 2, 3.5, 4)` | Aggregate over values (4.0) |
| `MAX([(2026-01-01T00:00:00Z, 42.0), (2026-01-31T00:00:00Z, 0.0)])` | Aggregate over a time series (42.0) |
| `INTEGRAL([(2026-01-01T00:00:00Z, 0.0), (2026-01-01T00:00:01Z, 4.0)])` | Trapezoidal integral over a time series in milliseconds (2000.0) |
| `CONCAT('Bericht-', YEAR('2026-07-30T11:17:18'))` | Nested functions ('Bericht-2026') |

Built-in functions: `YEAR`, `MONTH`, `DAY`, `HOURS`, `MINUTES`, `SECONDS`, `NOW`, `ID`, `MIN`, `MAX`, `AVG`, `INTEGRAL`, `CONCAT`.

See [grammar.ccc](src/main/congocc/grammar.ccc) for the full grammar.
