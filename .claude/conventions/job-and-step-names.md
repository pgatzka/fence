# Job, step and flow names

Do not define constants for the names of jobs, steps or flows. Write
the name as a string literal where it is needed.

Do not give a job or step that is exposed as `@Bean` an explicit name.
Build it with `new JobBuilder(jobRepository)` or
`new StepBuilder(jobRepository)`, so that it takes its bean name.

A job, step or flow that is not exposed as a bean has no bean name and
gets an explicit one.

Why: a name constant adds nothing over the literal, and the bean name
already names the job or step.
