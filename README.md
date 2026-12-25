# mc-plugin-server-limit

**FullJoinBypass** is a Paper plugin that lets specific players join a
server that has reached its `max-players` limit: a player holding the
`fulljoin.bypass` permission is allowed in even when the server is full,
checked through a soft-depended Vault permission provider.

## Install

1. Build or download `FullJoinBypass-<version>-<paper target>.jar`.
2. Put it in `plugins/` and start the server. A Vault-compatible permission
   plugin must be present and registered for bypass to be granted; without
   one, no player gets it. The provider may register after this plugin
   starts; it is looked up for each full-server check.
3. Grant `fulljoin.bypass` (default: `false`) to any player who should be
   allowed to join when the server is full.

This bypass covers only the player limit. If the server is also whitelisted,
the player must pass the whitelist as well: by being on it, by being an
operator, or with the `whitelist.bypass` permission of WhitelistBypass
(`mc-plugin-server-whitelist`).

It does not override other plugins: if one denies the player in the same check,
for example during maintenance, that denial stands. The one exception is a
plugin that denies at `LOWEST` priority before this one runs while the server is
full: that denial cannot be told apart from the player limit.

The bypass trusts the player UUID that Paper reports for the connection. Run
the server with `online-mode=true`, or behind a proxy that authenticates
players. With `online-mode=false`, a player who types the name of a bypass
holder receives that holder's UUID and therefore the bypass.

## Building

```
make test        # run the test suite
make build       # test and build a jar for the default Paper target
make build-all   # test and build a jar for every supported Paper target into dist/<target>/
make clean       # remove all build output
```

`make build-all` builds the targets in parallel; limit how many run at once with
`make build-all JOBS=2`. The supported Paper targets and their Java releases are
listed in the `PAPER_TARGETS` variable in the `Makefile`.

## Releases

`.forgejo/workflows/ci.yml` builds and tests every Paper version in the `Makefile` on each push to
`master`, pull request and `v*` tag. Pushes to `master` and pull requests that change no source or
Gradle files are skipped; the `paths` lists in the workflow say which files count. When all of them
pass, a push to `master` publishes snapshots of `dev.example:FullJoinBypass` to the Forgejo package
registry, such as `1.0.1-26.1-SNAPSHOT`. A tag such as `v1.0.0` publishes `1.0.0-26.1` and so on,
then creates a release without attached files. The version comes from the latest `v*` tag.
Publishing needs the Actions secret `PACKAGES_TOKEN`: an access token with the `write:package`
scope.

A tag also uploads each jar to Modrinth as a release. This needs the Actions variable `MODRINTH_PROJECT_ID` and the Actions secret
`MODRINTH_TOKEN`: a Modrinth token with the `CREATE_VERSION` scope. The Minecraft versions listed
for each jar are `game` in the workflow's `modrinth` job; update them when a new patch version is
supported. Without `MODRINTH_PROJECT_ID` the upload is skipped.
