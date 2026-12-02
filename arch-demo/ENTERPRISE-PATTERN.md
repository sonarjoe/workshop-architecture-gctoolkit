# Demo: an architecture pattern with an internal package

A second demo, on branch `demo-vertx-internal-leak`. It shows one feature from
[Enterprise architecture](https://docs.sonarsource.com/sonarqube-cloud/architecture-analysis/enterprise-architecture)
(open beta, Enterprise plan): **architecture patterns with interface design**.

The first demo (`demo-integration-parser-added`) shows a dependency the *project's* model
forbids. This one shows a rule that is defined once, for the whole organization, and
checked in every project that adopts it.

## The code change

Three small edits, on top of `main`:

| File | Change |
|---|---|
| `IT/.../shared/SharedAggregation.java` | adds `public StartingGun testonly;` and its import |
| `IT/src/main/java/module-info.java` | `requires com.microsoft.gctoolkit.vertx;` |
| `vertx/src/main/java/module-info.java` | qualified `exports ...vertx.internal.util.concurrent to com.microsoft.gctoolkit.integration;` |

`StartingGun` lives in `gctoolkit-vertx`, in a package literally named `internal`. The
module system now allows the access (the qualified export). The architecture should not.
This is the same point as the first demo: a module declaration grants access, it does not
make the dependency a good idea.

```
gctoolkit-integration ──→ gctoolkit-vertx / internal / util / concurrent / StartingGun
```

## Two different rules fire on this change

| Rule | Defined in | What it says |
|---|---|---|
| Project intended architecture (`intended-architecture.json`) | this project only | `gctoolkit-integration` may depend on `gctoolkit-api` and nothing else. So `integration → vertx` is a disallowed dependency. |
| The pattern below | the organization, once | Nothing outside a module may reach into its `internal` component. |

Be ready to say this out loud: the first rule is *"you may not depend on vertx at all"*. The
second is *"even where you may depend on vertx, you may not reach into its internals"*. The
second is the one that is reusable, and the one worth the pattern.

## Define the pattern

Needs the **Administer architecture** permission, and an organization admin must have
enabled enterprise architecture under *Administration > Organization settings*.

Go to *Enterprise architecture > Patterns > Create Pattern* (steps follow the docs):

1. **Pattern name:** `Module with internal package`.
2. **Structure:** *Add child component* twice: `io` and `internal`. Components are matched
   by name against packages or folders in whatever container the pattern is bound to.
3. **Relationships:** leave none drawn. Anything undrawn is forbidden, and the two
   components do not need to see each other for this demo.
4. **Interface design:** switch on *Enable interface design*. Mark `io` **public** and
   `internal` **internal**.
5. **Save.**

A pattern does nothing until a project adopts it. In the project, open the intended
architecture, select the `gctoolkit-vertx` group and bind the pattern to it. `vertx/io` and
`vertx/internal` are the folders the two components match.

## What to show

1. **The pattern page.** Two components, no arrows, one public and one internal. Point out
   it names nothing about GCToolKit: any project with an `internal` folder can adopt it.
2. **`main`.** Nothing under `vertx/internal` is referenced from outside the module, so the
   pattern reports nothing.
3. **`demo-vertx-internal-leak`.** The Deviations page names `SharedAggregation.java`.
   Open it: a field nobody uses, again. Nothing is broken.
4. **Edit the pattern** (for example mark `internal` public) and say that this changes
   what is checked in every project that adopted it, at its next analysis. That is the
   difference from a convention written on a wiki.

## Not yet measured

I could not run a scan from the environment this was written in, so the following are
**not** verified. Check them on the first run and then fill in the numbers:

- The deviation count on `demo-vertx-internal-leak`. Expect the project-level
  `integration → vertx` deviation, plus whatever the pattern reports for the `internal`
  component. Both name `SharedAggregation.java`.
- Whether the pattern binds cleanly to the existing `gctoolkit-vertx` group, or needs the
  vertx group to be given explicit `io` and `internal` child groups in
  `intended-architecture.json`.
- That branch type is long-lived (`demo-.*` regex), as in the first demo. `verify.sh`
  and `bootstrap.sh` have **not** been extended to this branch for the same reason.

## What this demo does not cover

Enterprise architecture also covers the cross-project map, system components, SDKs and
manual exit-point mapping. Those need several analyzed projects, which this single-repo
workshop does not have.
