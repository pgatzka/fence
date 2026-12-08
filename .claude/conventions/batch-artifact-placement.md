# Placement of Spring Batch artifacts

Define a Spring Batch artifact (job, step, flow, tasklet, reader,
writer and the like) in the class given by its kind and by whether it
is exposed as a bean.

- Exposed as `@Bean`: define it in the configuration class for its
  kind in the `configuration` package, such as `JobConfiguration`,
  `StepConfiguration` or `TaskletConfiguration`. Do not collect beans
  of different kinds in one configuration class.
- Not exposed as `@Bean`, for example because one is generated per
  game mode: create it in the factory class for its kind in the
  `factory` package, such as `JobFactory`, `StepFactory` or
  `FlowFactory`. Do not create it in a configuration class, not even
  in a private method.

Beans that are not Spring Batch artifacts are not covered.

Why: the kind of an artifact and whether it is a bean tell you exactly
which class defines it.
