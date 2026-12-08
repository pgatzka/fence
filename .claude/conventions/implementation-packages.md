# Packages for custom implementations

Put a custom implementation into a package named after its kind, in
the singular, directly under `io.github.pgatzka.fence`. A tasklet goes
into `tasklet`, for example `tasklet.ProvisionDirectoryTasklet` or
`tasklet.FileDownloadTasklet`.

Why: the kind of a class tells you which package it is in, and each
package holds one kind of thing.
