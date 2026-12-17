# Changelog

## [1.0.0](https://github.com/elixir-metatrack/api-server/compare/0.9.0...1.0.0) (2026-12-17)


### ⚠ BREAKING CHANGES

* **sample:** Sample requests and responses no longer expose MLST. The database migration permanently drops existing sample MLST values and obsolete MLST vocabularies.

### Features

* **admin:** add project recovery, dashboard and audit history ([881fdec](https://github.com/elixir-metatrack/api-server/commit/881fdecc35110c448afd9e4f150c23e02f4d7410))
* **assay:** add overwrite mode for experiment imports ([de29e30](https://github.com/elixir-metatrack/api-server/commit/de29e3090da4e96ca95721097195df86fd154c18))
* **assay:** report newly linked sample counts in experiment imports ([8c218da](https://github.com/elixir-metatrack/api-server/commit/8c218dad6e46539d36e06ff4d93946ea250daf3b))
* **auth:** grant system admins owner-level project access ([ace8bf8](https://github.com/elixir-metatrack/api-server/commit/ace8bf871032a084cff10219d2b6581e4862f823))
* **file:** allow overwriting pending import metadata ([640fa40](https://github.com/elixir-metatrack/api-server/commit/640fa40a640d54511f8fbf1986565365cc4cce3f))
* **sample:** add overwrite mode for sample sheet imports ([be397cf](https://github.com/elixir-metatrack/api-server/commit/be397cf468da4cfee61f0fe67a8792c8738656d4))
* **sample:** allow Unicode custom metadata keys ([60f942c](https://github.com/elixir-metatrack/api-server/commit/60f942ccfe71ec0e667a4327d62381fe0dd83e98))
* **sample:** remove built-in MLST field ([f5b9565](https://github.com/elixir-metatrack/api-server/commit/f5b9565863f6a75b59e7c279fffb7323140cb3b5))
* **sample:** report accepted import rows and detect no-op updates ([ea798b8](https://github.com/elixir-metatrack/api-server/commit/ea798b83efe3989a720bbe339b3b93dae5bac2a7))


### Bug Fixes

* **deps:** update aws-java-sdk-v2 monorepo to v2.57.13 ([#137](https://github.com/elixir-metatrack/api-server/issues/137)) ([e14f477](https://github.com/elixir-metatrack/api-server/commit/e14f47734f9cc72afd56ccde395106657514f18e))
* **deps:** update dependency io.quarkus.platform:quarkus-bom to v3.40.2 ([#152](https://github.com/elixir-metatrack/api-server/issues/152)) ([03ecdb7](https://github.com/elixir-metatrack/api-server/commit/03ecdb76a008c9f3aff74bf5e48ad33bc1fc6d5f))
* **deps:** update dependency org.apache.poi:poi-ooxml to v6.0.1 ([#158](https://github.com/elixir-metatrack/api-server/issues/158)) ([9295064](https://github.com/elixir-metatrack/api-server/commit/9295064709169eaf7e5c1a8dc1c702d0388c09c9))
* **deps:** update dependency software.amazon.awssdk:s3 to v2.58.0 ([566d902](https://github.com/elixir-metatrack/api-server/commit/566d90237b441ae01e2de5f7a4f8a3c23b1edeeb))
* **deps:** update quarkus ecosystem to v3.40.2.1 ([#159](https://github.com/elixir-metatrack/api-server/issues/159)) ([c4a7421](https://github.com/elixir-metatrack/api-server/commit/c4a742193a95d70a9a1534df97572b617b19a65a))


### Documentation

* **admin:** document system administration API and configuration ([740e311](https://github.com/elixir-metatrack/api-server/commit/740e3114c7260d7465c1638e9f7050e91fdfdd8d))
* **import:** document overwrite import endpoints ([338c800](https://github.com/elixir-metatrack/api-server/commit/338c800c82558c3b3046b53964538b9cb507adb5))
* **upload:** document upload batch response bodies ([d629261](https://github.com/elixir-metatrack/api-server/commit/d629261e272c171ea40a923a40932500b3b30ec7))


### Tests

* **import:** cover accepted counts and scoped partial imports ([ffe169e](https://github.com/elixir-metatrack/api-server/commit/ffe169e5f7c85f2f73c1ab8657f34049c6c70f1d))
* **import:** cover overwrite conflict handling ([2d0537e](https://github.com/elixir-metatrack/api-server/commit/2d0537ea231882c80769b6c62212906d946a3bab))
* **sample:** cover MLST as custom metadata ([fb689ef](https://github.com/elixir-metatrack/api-server/commit/fb689efa026ef62a8f2eab0c8092da84ddae8449))


### Miscellaneous Chores

* **assay:** remove unused OpenAPI schema import ([1c46a02](https://github.com/elixir-metatrack/api-server/commit/1c46a02568ba0e76ca6af6c7aa0a77b680d0a811))
* **deps:** update registry.access.redhat.com/ubi9/ubi-minimal docker tag to v9.9-1793829856 ([7ef9af8](https://github.com/elixir-metatrack/api-server/commit/7ef9af89b184220bd358bcc5eec30b9400a8a385))
* **dev:** bootstrap Keycloak database idempotently ([aa8fab8](https://github.com/elixir-metatrack/api-server/commit/aa8fab8dd21bbae0238bf6175963ae4144f544d5))
* **main:** release 0.9.1-SNAPSHOT ([ff9af1f](https://github.com/elixir-metatrack/api-server/commit/ff9af1fbb533c4695c3518efbd26788b9fb8ff27))

## [0.9.0](https://github.com/elixir-metatrack/api-server/compare/0.8.0...0.9.0) (2026-11-10)


### Features

* **file:** add multipart copy and object identity ([490c75d](https://github.com/elixir-metatrack/api-server/commit/490c75d1e9f45458381dfe603a5ef5d1fa6234c2))
* **upload:** add batch registration and ingestion ([18a7942](https://github.com/elixir-metatrack/api-server/commit/18a79420c6afdc87961759bfa85013e94f7e4187))
* **upload:** integrate SFTPGo and batch lifecycle ([eeb0fa4](https://github.com/elixir-metatrack/api-server/commit/eeb0fa483a7524325e0189033baa7a0c845480cd))


### Bug Fixes

* **deps:** update dependency software.amazon.awssdk:url-connection-client to v2.57.11 ([#133](https://github.com/elixir-metatrack/api-server/issues/133)) ([f8400c3](https://github.com/elixir-metatrack/api-server/commit/f8400c3f2bf88b9fcaf4dae9e85937c9d8fe9bfd))
* **deps:** update dependency software.amazon.awssdk:url-connection-client to v2.57.12 ([#135](https://github.com/elixir-metatrack/api-server/issues/135)) ([a95dc55](https://github.com/elixir-metatrack/api-server/commit/a95dc552878763b933418fa17101d6b7a9d13eb4))
* **deps:** update quarkus ecosystem to v3.40.1.2 ([6c61e53](https://github.com/elixir-metatrack/api-server/commit/6c61e5335b9cb15beca110502e7c92006acfb767))


### Code Refactoring

* **project:** extract authorization service ([7adafe4](https://github.com/elixir-metatrack/api-server/commit/7adafe4cbfa50cf3f020742cb91982c1c0c210e7))


### Documentation

* document upload batches and SFTPGo setup ([2144695](https://github.com/elixir-metatrack/api-server/commit/21446950ecd2106fdd63a7b24feb9823e5ec5229))


### Miscellaneous Chores

* **dev:** add SFTPGo development setup ([8353565](https://github.com/elixir-metatrack/api-server/commit/8353565bb3628240b8e0fa3cefd132bc32e85f66))
* **main:** release 0.8.1-SNAPSHOT ([191c0d1](https://github.com/elixir-metatrack/api-server/commit/191c0d16295b004c901c50772dd6fa983a46e75f))

## [0.8.0](https://github.com/elixir-metatrack/api-server/compare/0.7.0...0.8.0) (2026-11-06)


### Features

* add recipient-based project invitation functionality and test coverage ([1ecf718](https://github.com/elixir-metatrack/api-server/commit/1ecf718552b5bd5757d006466e490c6d95bc65bf))
* add test cases for user search service and controller ([5d5d4ae](https://github.com/elixir-metatrack/api-server/commit/5d5d4ae7afd1f55bb433877f60386eec313dac40))
* add user search functionality with caching and API endpoints ([86d36e1](https://github.com/elixir-metatrack/api-server/commit/86d36e18b950b67c2e29fb18cf218f1a59f45176))
* include membership role in project responses for authenticated users ([f69d222](https://github.com/elixir-metatrack/api-server/commit/f69d222f22a590aceaf88e68cfc69983c1c9a05d))


### Bug Fixes

* **deps:** update aws-java-sdk-v2 monorepo to v2.57.10 ([#125](https://github.com/elixir-metatrack/api-server/issues/125)) ([eef3b22](https://github.com/elixir-metatrack/api-server/commit/eef3b22fbbeee45d0685ffb5d56c9e8d1d094c17))
* **deps:** update aws-java-sdk-v2 monorepo to v2.57.6 ([#116](https://github.com/elixir-metatrack/api-server/issues/116)) ([d7ddf6c](https://github.com/elixir-metatrack/api-server/commit/d7ddf6cb0e73037c399abc8a81ceeae4dd2bb7ac))
* **deps:** update aws-java-sdk-v2 monorepo to v2.57.7 ([#119](https://github.com/elixir-metatrack/api-server/issues/119)) ([fc1ea2e](https://github.com/elixir-metatrack/api-server/commit/fc1ea2ef05b34a9716108b5981df62591db4fa20))
* **deps:** update aws-java-sdk-v2 monorepo to v2.57.8 ([#121](https://github.com/elixir-metatrack/api-server/issues/121)) ([75a268d](https://github.com/elixir-metatrack/api-server/commit/75a268d982756c756ca5e8f90b4ca3e81b417c78))
* **deps:** update dependency software.amazon.awssdk:s3 to v2.57.5 ([#109](https://github.com/elixir-metatrack/api-server/issues/109)) ([40a52e2](https://github.com/elixir-metatrack/api-server/commit/40a52e2b71d2cef740803ccdfbd21634f0468104))
* **deps:** update dependency software.amazon.awssdk:s3 to v2.57.9 ([#124](https://github.com/elixir-metatrack/api-server/issues/124)) ([0805041](https://github.com/elixir-metatrack/api-server/commit/0805041ea943c3892b93a609c346d565475cb2a6))
* ensure samples are associated correctly with assays during CSV imports ([261af8a](https://github.com/elixir-metatrack/api-server/commit/261af8aa0911ca87a0e104b772d1b3708c26d95b))
* fix standardization of sample to sample name parsing ([3cd019e](https://github.com/elixir-metatrack/api-server/commit/3cd019efdfedf4e0c7a467b907ce831984dc307c))
* flush EntityManager during CSV import to persist pending file associations ([26355d7](https://github.com/elixir-metatrack/api-server/commit/26355d705ad181142d59b34bf96eba7399a7f85a))


### Documentation

* document realm-wide user search API ([bf92bbc](https://github.com/elixir-metatrack/api-server/commit/bf92bbca07a0a5bc74bca24c3b31456760deab4b))


### Miscellaneous Chores

* add local compose stack and remote dev env example ([ba973a4](https://github.com/elixir-metatrack/api-server/commit/ba973a4e8842b399566e012174ab05d5d175ad26))
* add local development environment setup ([fa95ea3](https://github.com/elixir-metatrack/api-server/commit/fa95ea36646ed7c584c84f23c317befe3fe232da))
* add local Scalar Keycloak client ([04a337f](https://github.com/elixir-metatrack/api-server/commit/04a337fdd73fcc8b05e40d374aa3626abfbe8f85))
* allow md5 to be blank even when filenames are provided ([4a5cfde](https://github.com/elixir-metatrack/api-server/commit/4a5cfde72c1f8b2cacaf3ed8ba06bdcbd3bc6b38))
* Better OpenAPI annotations for API documentation across controllers and models ([f00e4be](https://github.com/elixir-metatrack/api-server/commit/f00e4bea7a7f49f27d57d95e078bebd70e48946c))
* **deps:** update dependency java-jdk to v25 ([a779ca1](https://github.com/elixir-metatrack/api-server/commit/a779ca1c1bce3bd14228f708feb624b37a145bbd))
* **deps:** update registry.access.redhat.com/ubi9/ubi-minimal docker tag to v9.8-1793253163 ([f323a96](https://github.com/elixir-metatrack/api-server/commit/f323a96a50bf6a3ce141e37a7712517fa984c087))
* document local development workflow ([b31459f](https://github.com/elixir-metatrack/api-server/commit/b31459fbc2a352ad4f9ddb00d5f439a33de179e2))
* ignore .env files while keeping examples ([c15eb41](https://github.com/elixir-metatrack/api-server/commit/c15eb4120809ef50daa9fa9f441675a4cb53963d))
* Keep security-event configuration explicit across Quarkus test-profile restarts ([f2be9f7](https://github.com/elixir-metatrack/api-server/commit/f2be9f7d6408022cd6916efe30dbc7ccff8ff51c))
* **main:** release 0.7.1-SNAPSHOT ([da3bbc4](https://github.com/elixir-metatrack/api-server/commit/da3bbc479f1ed8737c19f84e835e742099a56c1b))
* standardize experiment templates and logic to use "Sample Name" header instead of "Sample" ([bddfdfd](https://github.com/elixir-metatrack/api-server/commit/bddfdfd260157256998089af05b9c472e88c69a5))
* upgrade project to Java 25 across docs, dependencies, and Dockerfiles ([b6a2202](https://github.com/elixir-metatrack/api-server/commit/b6a22027d5ae8ffa7cc39c4ad439070bfbe9ae75))

## [0.7.0](https://github.com/elixir-metatrack/api-server/compare/0.6.0...0.7.0) (2026-10-27)


### Features

* add accession fields to sample requests, services, and response classes ([c07c051](https://github.com/elixir-metatrack/api-server/commit/c07c051b303f0eabc754eea4c9ae0d9c5aedfec3))
* add accession fields to spreadsheet exports and update documentation ([ed94688](https://github.com/elixir-metatrack/api-server/commit/ed94688ea8fe36813e33d215b8b4427dcfcc966f))
* add accession fields to vocabulary catalog and metadata field service ([8a1052c](https://github.com/elixir-metatrack/api-server/commit/8a1052c0f3c41e4600a44d8a8a29f5adc368c6c7))
* add additional metadata fields for sample table and migrations ([938c07a](https://github.com/elixir-metatrack/api-server/commit/938c07a0baeeb2adc789826373ad3f8799263ed8))
* add experiment and run accession fields to assay table and entity ([35609a2](https://github.com/elixir-metatrack/api-server/commit/35609a29cc184c7385ffb82d3230916a41b68c1f))
* add project metadata fields to database schema and entity model ([f0899b2](https://github.com/elixir-metatrack/api-server/commit/f0899b2c6150558564cb57039cd0df7f3ee04597))
* add project publication entity, API endpoints, database schema, and tests ([8f0079c](https://github.com/elixir-metatrack/api-server/commit/8f0079ca753689102295e9edc306118ff021e4a8))
* enable metadata column creation during sample sheet imports ([2772ea2](https://github.com/elixir-metatrack/api-server/commit/2772ea26e30beeb47b9988c94fc54e6e953c1042))
* extend accession field support to assays, services, exports, and imports ([f9b0e73](https://github.com/elixir-metatrack/api-server/commit/f9b0e73f50c0469f9e236063ebb0438c29423da4))
* extend project service with metadata fields, validation, and tests ([28e86aa](https://github.com/elixir-metatrack/api-server/commit/28e86aa980df4c5de07bb8348f11cf192d657805))


### Bug Fixes

* correct misapplied migration scripts for project metadata and publications tables ([c63f113](https://github.com/elixir-metatrack/api-server/commit/c63f1135a193a55e98ecaf1650475f310c216211))
* **deps:** update aws-java-sdk-v2 monorepo to v2.57.4 ([#106](https://github.com/elixir-metatrack/api-server/issues/106)) ([53ae77c](https://github.com/elixir-metatrack/api-server/commit/53ae77cf3bcb43cacc6ce0a8c252490320c129fb))
* **deps:** update dependency org.apache.poi:poi-ooxml to v6 ([a3b6beb](https://github.com/elixir-metatrack/api-server/commit/a3b6beb2b5403aa4d1efe691f1b6f673a126fc53))
* fix keycloak profile attribute mapping ([e932719](https://github.com/elixir-metatrack/api-server/commit/e932719ea5d768d0b847466657b6416c20a89c0f))
* update CSV parsing logic for the new template format ([ca85cae](https://github.com/elixir-metatrack/api-server/commit/ca85caefed5b16e096961d0aa8fb659c2646e087))


### Tests

* enhance assay tests with additional experiment and run accession scenarios ([b2668ff](https://github.com/elixir-metatrack/api-server/commit/b2668ffcb97be82478ca307a0da0641437e00c0d))
* extend CSVExperimentImportServiceTest with optional accession scenarios ([20703b8](https://github.com/elixir-metatrack/api-server/commit/20703b8e83ad2a51001cd56cb751770332e6414f))
* extend validation and import tests for accession fields in metadata services and CSV imports ([5ee5a67](https://github.com/elixir-metatrack/api-server/commit/5ee5a6728f2da878d0fab906417826f4901a1049))
* freeze GlobalSampleVocabularyMigrationTest catalog to v1.0.7 for stable migration validation ([b693580](https://github.com/elixir-metatrack/api-server/commit/b6935808c371388db585a0639f7a29ea7f710111))
* replace TestTransaction with QuarkusTransaction for fixture management ([a9cde86](https://github.com/elixir-metatrack/api-server/commit/a9cde868b7abca0e408ad610bfa8ee1b97e4b0cf))
* update tests to parse headers according to the new templates ([c011322](https://github.com/elixir-metatrack/api-server/commit/c011322d0dbf68335aa7b985df1c1a39840b0cbf))


### Miscellaneous Chores

* **deps:** update maven plugins to v3.6.1 ([830a81b](https://github.com/elixir-metatrack/api-server/commit/830a81bf3bb88a8091a2c23d69c7884232484d76))
* **main:** release 0.6.1-SNAPSHOT ([5522bbf](https://github.com/elixir-metatrack/api-server/commit/5522bbff30b53295691424706e99bca8497d1f13))
* replace template files with updated ones ([1168454](https://github.com/elixir-metatrack/api-server/commit/116845456aa1ee83283cedc70289180c3e5679fc))
* replace template files with updated ones ([adebdd6](https://github.com/elixir-metatrack/api-server/commit/adebdd6ce4f7d902fa264ad7ee7b56ffdd85b2f2))

## [0.6.0](https://github.com/elixir-metatrack/api-server/compare/0.5.0...0.6.0) (2026-10-23)


### Features

* add Keycloak profile representation and update support in admin client ([5cf1190](https://github.com/elixir-metatrack/api-server/commit/5cf1190f54f4de0acdd303c520ef6e8c95c08258))
* add support for purging all object versions in S3, refine file deletion logic ([d57c160](https://github.com/elixir-metatrack/api-server/commit/d57c1606cc8842ed8f3e712a1dca7351ffadb1b9))
* add tooltip field to SampleMetadataField with database migration ([09ddb15](https://github.com/elixir-metatrack/api-server/commit/09ddb15e9873899019072b57aa471489fc621a8b))
* add tooltip support to SampleMetadataField with validation and service updates ([b3bb26e](https://github.com/elixir-metatrack/api-server/commit/b3bb26eea2dc86af39b32399dcbc08ca860b0e92))
* export sample and experiment data as importable Excel workbooks ([1fd5cd6](https://github.com/elixir-metatrack/api-server/commit/1fd5cd64f14f485ca18ba8a00c1e2c808ee99dc3))
* implement user profile update and validation with Keycloak integration ([a2946b9](https://github.com/elixir-metatrack/api-server/commit/a2946b9db6f8219af468d48a9e4d18fa5ce284f2))
* introduce PresignController for upload/download URL generation and refine file deletion in FileController ([da03173](https://github.com/elixir-metatrack/api-server/commit/da03173b9991b6bb1f8a96d5f5de1938fcc9c265))


### Bug Fixes

* **deps:** update aws-java-sdk-v2 monorepo to v2.56.0 ([58d86b1](https://github.com/elixir-metatrack/api-server/commit/58d86b111a75f506945746672e50f967d416c9e4))
* **deps:** update aws-java-sdk-v2 monorepo to v2.57.3 ([9776913](https://github.com/elixir-metatrack/api-server/commit/977691310ddeb597c3bc79345d35e8a6b7d41fef))
* **deps:** update quarkus ecosystem to v3.40.1.1 ([#95](https://github.com/elixir-metatrack/api-server/issues/95)) ([f8085b2](https://github.com/elixir-metatrack/api-server/commit/f8085b2bdca3221b8f519315c68c5f6372a225d4))
* preserve spreadsheet numeric values and validate collection dates ([dccaed2](https://github.com/elixir-metatrack/api-server/commit/dccaed22eef1d73338d7fbf3024a4648c3092159))


### Code Refactoring

* clarify spreadsheet conversion and vocabulary validation ([0c5817c](https://github.com/elixir-metatrack/api-server/commit/0c5817c5e092d2b5f29c9f749ef24c8268cf8f6e))


### Documentation

* add API documentation for self-service profile read and update operations ([3e4382a](https://github.com/elixir-metatrack/api-server/commit/3e4382a117abc7f204f8d8e4ac3b62263174208e))
* update spreadsheet button names and TSV selection behavior ([b95c413](https://github.com/elixir-metatrack/api-server/commit/b95c4139a93c705cdfc005bafeaf5aa867852586))


### Tests

* add DatabaseMigrationTest and remove redundant freshInstallation test in SubProjectMigrationTest ([3f3b13a](https://github.com/elixir-metatrack/api-server/commit/3f3b13a05ad7e61b2053d2e8bbd70ea1fd726ea3))
* add tests for file deletion logic in FileController, S3 storage, and HTTP endpoints ([0701e32](https://github.com/elixir-metatrack/api-server/commit/0701e32c22e984a3af3cdff0c54e137d17dadb7e))
* add unit tests for Keycloak profile client including serialization, deserialization, and error handling scenarios ([7aeae0d](https://github.com/elixir-metatrack/api-server/commit/7aeae0d125f740f8c9416312b49efa43cb10c6d0))
* add unit tests for optional tooltip validation, patching, and creation scenarios ([c733951](https://github.com/elixir-metatrack/api-server/commit/c733951578258e8689152e3b6867f4dec288090f))
* add unit tests for user profile components including normalization, validation, and service interactions ([39f1757](https://github.com/elixir-metatrack/api-server/commit/39f1757398e85e23ce80ed443bf10b447ecc4121))


### Continuous Integration

* add GitHub Actions workflow for build, test, and workflow validation ([be55734](https://github.com/elixir-metatrack/api-server/commit/be5573424db04bcdfc7f634e6ebede3c35a58bd8))


### Miscellaneous Chores

* **deps:** update actions/upload-artifact action to v7 ([b73f9fe](https://github.com/elixir-metatrack/api-server/commit/b73f9fe982eb8a1cc0844a7d8932526a40b946c7))
* **deps:** update dependency maven to v3.10.0 ([aa8ce92](https://github.com/elixir-metatrack/api-server/commit/aa8ce92836920852f3e0885bf4bf8f5fffda433b))
* **deps:** update dependency org.mockito:mockito-junit-jupiter to v5.24.0 ([8e42100](https://github.com/elixir-metatrack/api-server/commit/8e421002ae6a77e2cdc124df2daec6ab03109f04))
* **deps:** update postgres docker tag to v18 ([982d669](https://github.com/elixir-metatrack/api-server/commit/982d669f16fc6d06a2be4907fe8c3e9982e3cb2f))
* **main:** release 0.5.1-SNAPSHOT ([a70bc04](https://github.com/elixir-metatrack/api-server/commit/a70bc04ffe1afb2872ea02947c370841c7569df4))

## [0.5.0](https://github.com/elixir-metatrack/api-server/compare/0.4.0...0.5.0) (2026-10-16)


### Features

* add API controllers and models for managing global assay vocabularies ([0e31707](https://github.com/elixir-metatrack/api-server/commit/0e317075600a655f27bcb5f20401f1006ce647cf))
* add controllers, request/response models, and validation for project invitation APIs ([a5062fc](https://github.com/elixir-metatrack/api-server/commit/a5062fcd274ac53e84e5ef0cb618411a771fb0f0))
* add CSVExperimentRowWriter for handling row-level assay updates and refactor CSV import services to improve modularity and error handling ([2051b9d](https://github.com/elixir-metatrack/api-server/commit/2051b9d4c646f1c9ba6687f004e98161d115b906))
* add database schema and domain model for project invitations and notifications ([a214fb8](https://github.com/elixir-metatrack/api-server/commit/a214fb85f1abeac87bdb3526375bb1406611b16e))
* add domain model and database schema for global assay vocabularies and terms ([35a954a](https://github.com/elixir-metatrack/api-server/commit/35a954a231968eec0f6189c958eb9875af8c09b6))
* add email normalization and lookup functionality for Keycloak users ([c078220](https://github.com/elixir-metatrack/api-server/commit/c0782207cdda63e7c4823cc292ff1710c66cef34))
* add metadata conflict detection in CSV import to prevent overwrites of existing assay values ([90db9da](https://github.com/elixir-metatrack/api-server/commit/90db9dab45a472805816c9277363828ca6e29357))
* add ProjectInvitationTransactions to handle project invitation lifecycle and configuration options ([e1a688b](https://github.com/elixir-metatrack/api-server/commit/e1a688bf9e58be78598437c9ce00841b11738b76))
* add quarkus-mailer dependency to support email functionality ([5ff9d8a](https://github.com/elixir-metatrack/api-server/commit/5ff9d8a9e5a5338cc73339c11d4df17701c7de08))
* add ReadRole enumeration and integrate file read roles into CSV import process ([826a828](https://github.com/elixir-metatrack/api-server/commit/826a8281d53ddaa71a3e909a81d211d769beb318))
* add services, models, and validation for assay vocabulary management and validation ([ae99de6](https://github.com/elixir-metatrack/api-server/commit/ae99de664bbbe326a80cd41e594d96b47e9c88d0))
* extend Keycloak user representation with email fields and add email lookup functionality ([fbe6d5f](https://github.com/elixir-metatrack/api-server/commit/fbe6d5f7ed78799fc43ac40cc2ac0feaf74b43b0))
* implement InvitationEmailService for rendering and sending project invitation emails ([456a6e5](https://github.com/elixir-metatrack/api-server/commit/456a6e5760da53f3aa421a96d9b60d8499023c9f))
* implement NotificationService with synchronization, pagination, and read-state update handling ([076bc83](https://github.com/elixir-metatrack/api-server/commit/076bc83001e292661853d751bbc4c6a3d53696dc))
* implement project locking with pessimistic writing to prevent concurrent modifications ([b467852](https://github.com/elixir-metatrack/api-server/commit/b467852db9e2a496f521094205564263d3c7c984))
* implement ProjectInvitationService to manage creation, listing, acceptance, and revocation of project invitations ([1025c52](https://github.com/elixir-metatrack/api-server/commit/1025c52204b2a975a1d96e6f940fe9e6db5606fd))
* integrate assay vocabulary validation in CSV import and AssayService ([c942f0a](https://github.com/elixir-metatrack/api-server/commit/c942f0a7b708def012ce9de032751b889f1e19db))
* integrate sample vocabulary validation into CSV import process ([37195fc](https://github.com/elixir-metatrack/api-server/commit/37195fc52cb25d06336991c858ce060430946bd7))
* introduce InvitationCoordinator and InvitationDeliveryTransactions to manage invitation delivery orchestration and lifecycle ([318cd05](https://github.com/elixir-metatrack/api-server/commit/318cd05739f8166e2a55005c37c4127f7ace3bea))
* introduce InvitationCoordinator and InvitationDeliveryTransactions to manage invitation delivery orchestration and lifecycle ([18dec52](https://github.com/elixir-metatrack/api-server/commit/18dec52aabdd76f51b74016d6e24f3c96affc2e1))


### Bug Fixes

* correct library layout value in experiment_SE.csv template ([926125c](https://github.com/elixir-metatrack/api-server/commit/926125c34e36d4e01e892519a3d59b57bed0d996))
* **deps:** update aws-java-sdk-v2 monorepo to v2.54.20 ([fd13530](https://github.com/elixir-metatrack/api-server/commit/fd135309888a93cff8e0978cdb17fa20587ad3f7))
* **deps:** update aws-java-sdk-v2 monorepo to v2.55.0 ([6d91311](https://github.com/elixir-metatrack/api-server/commit/6d913110ffdfa9803bbe2b277e7ae3739ba721db))
* **deps:** update quarkus ecosystem to v3.39.3 ([e3f9c33](https://github.com/elixir-metatrack/api-server/commit/e3f9c33de74697eb83cad0d0a14f739841b394ce))
* **deps:** update quarkus ecosystem to v3.39.4 ([a805588](https://github.com/elixir-metatrack/api-server/commit/a805588e491ad46e64470f297ca530751fcb03f2))
* **deps:** update quarkus ecosystem to v3.40.1 ([b7772b5](https://github.com/elixir-metatrack/api-server/commit/b7772b59b2a276703771de5d5e1f7cac2218ce8e))
* enforce sub-project scope and root ownership ([6c3395f](https://github.com/elixir-metatrack/api-server/commit/6c3395f86818c1f81eeccc97bbb0055a7e5b79e6))
* handle empty allowed terms in assay vocabulary validation ([c1a31fb](https://github.com/elixir-metatrack/api-server/commit/c1a31fb2aa31af55930a9e920352ad689432d9a4))
* handle empty allowed terms in sample vocabulary validation ([a88b579](https://github.com/elixir-metatrack/api-server/commit/a88b57969380d2615c5211bdf5fbef345819d8c8))
* protect project owner role changes ([fe3f3b2](https://github.com/elixir-metatrack/api-server/commit/fe3f3b26be5c54f9dc83c6811fad6f6b528a88a1))
* resolve duplicate file reference handling within import rows and improve error validation ([a93dff5](https://github.com/elixir-metatrack/api-server/commit/a93dff535e889452c9a516770058980c34e8fdf6))
* Return empty vocabularies for unconfigured fields ([09b2bff](https://github.com/elixir-metatrack/api-server/commit/09b2bffbea5473d21fc6f596f8a182249755e474))


### Documentation

* update README with detailed documentation for invitation and notification APIs, lifecycle, configuration, and usage ([8788f0e](https://github.com/elixir-metatrack/api-server/commit/8788f0eb0d43c167b373e8b3f40aab5748f92484))


### Tests

* add comprehensive unit and integration tests for user verification, invitation delivery, email rendering, and notifications ([adc7e4a](https://github.com/elixir-metatrack/api-server/commit/adc7e4ae29721cb5fe1b55452a41eca6782d1c68))
* add comprehensive unit tests for assay vocabulary services, controllers, and migration ([7130f0a](https://github.com/elixir-metatrack/api-server/commit/7130f0ac923604c7d843895952e34e64398ba3be))
* add unit test for CSV import rejecting rows with invalid vocabulary values ([c7507fa](https://github.com/elixir-metatrack/api-server/commit/c7507faffc915d8098923481765472682d787480))
* enhance CSV import tests to validate metadata preservation, conflict handling, and error reporting ([5a82b32](https://github.com/elixir-metatrack/api-server/commit/5a82b32469682491b02ca728705f4d1db658d885))
* extend unit tests for assay and sample CSV imports to cover edge cases and ensure robust validation ([f319b55](https://github.com/elixir-metatrack/api-server/commit/f319b55ee2c49329ebc5eb81edb6ce190519d908))
* update identity and member response tests ([8180b1f](https://github.com/elixir-metatrack/api-server/commit/8180b1fefd70ec1befb2c418f94690550a138c03))


### Miscellaneous Chores

* **main:** release 0.4.1-SNAPSHOT ([3ca6b9b](https://github.com/elixir-metatrack/api-server/commit/3ca6b9b1d32ebf13e614de4e348038fbab2956dd))
* remove inferred columns from sample templates ([6db3c21](https://github.com/elixir-metatrack/api-server/commit/6db3c218caa26e96dfd13ea1a33eda3227f79ee6))
* replace deprecated template files ([8820bd1](https://github.com/elixir-metatrack/api-server/commit/8820bd1d239d2c1183c9978e2d5d32ae584ff118))
* setup a basic agents.md file with project guidance ([1b56192](https://github.com/elixir-metatrack/api-server/commit/1b56192ac5c39d01b59305e3b1e84d2518f6b580))

## [0.4.0](https://github.com/elixir-metatrack/api-server/compare/0.3.0...0.4.0) (2026-09-10)


### Features

* add CSV experiment import functionality with error handling and enhanced file validation ([ee85ba2](https://github.com/elixir-metatrack/api-server/commit/ee85ba210e703ed0a9b8ed851308476dad845ec3))
* add endpoint for retrieving storage statistics ([46dedf4](https://github.com/elixir-metatrack/api-server/commit/46dedf4f787c29fba2bd86e7adbef18b9bf31e3b))
* add endpoint to retrieve assays for a sample by project ([6eef196](https://github.com/elixir-metatrack/api-server/commit/6eef196c705328c374a5525fd99beba1b9199f9d))
* add ProjectStatisticsController with storage statistics endpoint ([b40a1a4](https://github.com/elixir-metatrack/api-server/commit/b40a1a412f028f0e04057d146cc23a9b0f07e698))
* add storage statistics aggregation ([98108d9](https://github.com/elixir-metatrack/api-server/commit/98108d931cab6f89bfe375e38e3d45417abd45ce))
* add support for sequencing metadata and file MD5 in database schema and domain model ([d7e2d69](https://github.com/elixir-metatrack/api-server/commit/d7e2d69a3a8bf4d9d4eea85daa3533f361bb67d5))
* enhance CSV parsing with duplicate header detection, custom metadata resolution, and additional unit tests ([0cad222](https://github.com/elixir-metatrack/api-server/commit/0cad222f8fc9ea4414c58564eff138472cfb4250))
* include sample count in ProjectResponse ([fcb1d0e](https://github.com/elixir-metatrack/api-server/commit/fcb1d0ed28ea4869d92202f1a035fa4d81fe418a))
* refactor CSV parsing to handle metadata fields and improve preamble handling ([c9de1e2](https://github.com/elixir-metatrack/api-server/commit/c9de1e2d664c2a45c54b1ca072e0c382238298f2))


### Bug Fixes

* **deps:** update aws-java-sdk-v2 monorepo to v2.54.10 ([849f825](https://github.com/elixir-metatrack/api-server/commit/849f8250ce8040eedf615a182073c9a5cd2b42fc))
* **deps:** update aws-java-sdk-v2 monorepo to v2.54.13 ([8f817e5](https://github.com/elixir-metatrack/api-server/commit/8f817e5baadd3eea64015c50790b66b8ba07c4e9))
* **deps:** update aws-java-sdk-v2 monorepo to v2.54.15 ([353d0dc](https://github.com/elixir-metatrack/api-server/commit/353d0dc0672c9be811c99631e3d64fc7ba9f2b30))
* **deps:** update aws-java-sdk-v2 monorepo to v2.54.9 ([f307d9a](https://github.com/elixir-metatrack/api-server/commit/f307d9a944d036a3c6bcd930f8c92f122cc6a119))
* **deps:** update quarkus ecosystem to v3.39.1 ([f4987fb](https://github.com/elixir-metatrack/api-server/commit/f4987fb387083b6aebddafc3abe856823f4a89ff))
* **deps:** update quarkus ecosystem to v3.39.2 ([7d1641d](https://github.com/elixir-metatrack/api-server/commit/7d1641d4ef749115b74729d37e223d11e9b699c4))
* move file listing to the assay controller ([bb008fe](https://github.com/elixir-metatrack/api-server/commit/bb008fe5d34e5f5e86b7b34cfe7f0b0e5e9aae53))
* update `getAllAssaysInSample` to return a list instead of an empty OK response ([c697aff](https://github.com/elixir-metatrack/api-server/commit/c697affb4c2e322c8c14b0d9094fb29b7a84e256))


### Tests

* add unit tests for CSVExperimentImportSupport parsing methods ([5ed1a81](https://github.com/elixir-metatrack/api-server/commit/5ed1a81f08e505bd9d598cbb36ee567dbb6f11f9))
* add unit tests for S3 object storage and project statistics functionality ([82ba45f](https://github.com/elixir-metatrack/api-server/commit/82ba45f92ac3786933cc434500712922d8c57e7c))


### Miscellaneous Chores

* add updated templates ([749401c](https://github.com/elixir-metatrack/api-server/commit/749401c0ca27cc4ed4aa1c94d256cd4be4c5f585))
* **deps:** update actions/setup-java action to v6 ([8f9ec7d](https://github.com/elixir-metatrack/api-server/commit/8f9ec7d3da1cb310822bd4b7a762a60c9ef76257))
* **deps:** update maven plugins ([8309a56](https://github.com/elixir-metatrack/api-server/commit/8309a565dc420104bfb2d6b66e759d5b3de57e9a))
* **main:** release 0.3.1-SNAPSHOT ([a13fe05](https://github.com/elixir-metatrack/api-server/commit/a13fe057c1a2c8414dfbfd968b4a3160b9eb6848))
* remove outdated templateV1.csv file ([3fa45c8](https://github.com/elixir-metatrack/api-server/commit/3fa45c88b57b81a56b80d930b6ea6a7ed32702d8))

## [0.3.0](https://github.com/elixir-metatrack/api-server/compare/0.2.0...0.3.0) (2026-08-19)


### Features

* add global sample vocabulary management with CRUD operations ([991c9e5](https://github.com/elixir-metatrack/api-server/commit/991c9e53309c7d98542394b08b4e5f8596a5c176))
* add Keycloak admin client configuration ([3689b6c](https://github.com/elixir-metatrack/api-server/commit/3689b6ce4830dee57a92323e9be2042d54cae28f))
* add Keycloak user lookup service ([5652e7f](https://github.com/elixir-metatrack/api-server/commit/5652e7fdae6c8d590425dd9925fc2f9b24886ca2))
* add role-claim-path configuration for Keycloak roles mapping ([70b3013](https://github.com/elixir-metatrack/api-server/commit/70b3013173af0c3cdb0f93fea4e9412f9ff6f723))
* enhance error handling for Keycloak user lookup service ([56fe287](https://github.com/elixir-metatrack/api-server/commit/56fe287706321b3dc4000f958cda9a9f9d83e3bc))
* enhance KeycloakIdentityException logging with detailed cause chain tracing ([d9bba52](https://github.com/elixir-metatrack/api-server/commit/d9bba520231eda463429c5effd4334a1aeebc709))
* extend support for global and project sample vocabularies ([d9a49d5](https://github.com/elixir-metatrack/api-server/commit/d9a49d534e041d75346aa2e4f65d26684d8a9c5a))
* integrate username resolution in project services ([b160df1](https://github.com/elixir-metatrack/api-server/commit/b160df157119972466f5c227a94eda409cad8112))


### Bug Fixes

* **deps:** update aws-java-sdk-v2 monorepo to v2.53.3 ([03ba061](https://github.com/elixir-metatrack/api-server/commit/03ba06110cbf9da3337247472b4b98c719884c9c))
* **deps:** update quarkus ecosystem to v3.38.2 ([d289081](https://github.com/elixir-metatrack/api-server/commit/d289081357bd05ef08255ee72dcad6c80f1105ad))


### Tests

* add test coverage for keycloak admin client integration ([2696cee](https://github.com/elixir-metatrack/api-server/commit/2696cee153e246e55362825376333d6bdc408156))
* add unit tests for built-in field rejection and vocabulary rule composition ([f555f1f](https://github.com/elixir-metatrack/api-server/commit/f555f1f5c44c104b1dfbf2620c248209718c38be))
* add unit tests for global sample vocabulary management and migration ([e28ab71](https://github.com/elixir-metatrack/api-server/commit/e28ab715fc3832a5efa866b555a4890f68a82e2a))


### Miscellaneous Chores

* **main:** release 0.2.1-SNAPSHOT ([2cb474e](https://github.com/elixir-metatrack/api-server/commit/2cb474ecde981cb0d48ce2dc1d975f5787e1d648))
* update .env.example with extended Keycloak configuration options ([e546069](https://github.com/elixir-metatrack/api-server/commit/e546069a6171cf67a5707c504a0ec78f28861acb))

## [0.2.0](https://github.com/elixir-metatrack/api-server/compare/0.1.0...0.2.0) (2026-08-11)


### Features

* add daily sample count APIs and pagination logic ([3748fdc](https://github.com/elixir-metatrack/api-server/commit/3748fdcdefd51202b820e22e24bee9f35fb3dfa0))
* add Flyway migration for custom sample metadata tables ([71ebad4](https://github.com/elixir-metatrack/api-server/commit/71ebad4a5f8108b820edffb74d20dc7bb51427db))
* add Flyway migration for custom sample metadata tables ([412e014](https://github.com/elixir-metatrack/api-server/commit/412e014c49541be740c2ae81f33fa33e0b31e686))
* add Flyway migration for custom sample metadata tables ([c007ef8](https://github.com/elixir-metatrack/api-server/commit/c007ef8f57b054ae542af3b4ce7802ecca2b8c6a))
* add metadata fields to `sample` table and update Sample model ([7e036f9](https://github.com/elixir-metatrack/api-server/commit/7e036f9a3f227e81112c70cc58792a56debbbecc))
* add metadata models for samples and projects ([6a7467a](https://github.com/elixir-metatrack/api-server/commit/6a7467afdb9e893852bd33a11583cfb0efd618bd))
* add sample vocabulary functionality ([58daa17](https://github.com/elixir-metatrack/api-server/commit/58daa1725afd15562daa2a83c6cda8361dffd46f))
* add sample vocabulary models and Flyway migration ([f603432](https://github.com/elixir-metatrack/api-server/commit/f6034320567bd48f4b8c90306a44bd870e051a53))
* associate files with both samples and assays ([cd3574c](https://github.com/elixir-metatrack/api-server/commit/cd3574c1c851bbb4391697db1a9151aa608d5080))
* automate releases with Release Please integration ([fd3dced](https://github.com/elixir-metatrack/api-server/commit/fd3dced28399d2c3e00bfc36b04204ac0b25597f))
* **config:** enable Flyway migrations at application startup ([172e7d1](https://github.com/elixir-metatrack/api-server/commit/172e7d1c961d9aa0d6b33ac6a170a6944896f32d))
* **config:** externalize sensitive config values to env vars ([57dc233](https://github.com/elixir-metatrack/api-server/commit/57dc233be7b99bde432d2e3703a9653c574295f9))
* extend sample model and services to support custom metadata ([94fa01d](https://github.com/elixir-metatrack/api-server/commit/94fa01db3d10abeb5499c8498e09b7ddb7546fce))
* extend sample model and services to support custom metadata ([cf72f05](https://github.com/elixir-metatrack/api-server/commit/cf72f05fd6b2ef7ba46fb0e5f5f30ff8d34a6eeb))
* extend user model with country, institution, and orcid properties ([5544140](https://github.com/elixir-metatrack/api-server/commit/5544140e38dbc8187ca967a162e3b900e30cb420))
* replace MinIO integration with S3-compatible storage and add upload reconciliation ([1f30c75](https://github.com/elixir-metatrack/api-server/commit/1f30c758faa34de4217a048e11606a90b49471fd))
* track file uploader with `uploaded_by` field and update related models ([d9da885](https://github.com/elixir-metatrack/api-server/commit/d9da885864468bfd52cb8fe66afea720b6498bab))
* update CRUD to include additional fields in sample model ([9bc5b79](https://github.com/elixir-metatrack/api-server/commit/9bc5b799c8b326b71884bf640b6481f009ac3eac))


### Bug Fixes

* **deps:** update aws-java-sdk-v2 monorepo to v2.48.1 ([6779b86](https://github.com/elixir-metatrack/api-server/commit/6779b865ee87ec31b8ccd46b7c531351afe576e1))
* **deps:** update aws-java-sdk-v2 monorepo to v2.51.4 ([7bcd861](https://github.com/elixir-metatrack/api-server/commit/7bcd861814d727406455188aa5d7c656508df0d6))
* **deps:** update quarkus ecosystem to v3.35.4 ([08d586e](https://github.com/elixir-metatrack/api-server/commit/08d586e29e0a52867e58c5d94fb5d294e36d84a9))
* **deps:** update quarkus ecosystem to v3.36.1 ([3c11eb9](https://github.com/elixir-metatrack/api-server/commit/3c11eb9afdb4455a872b4dfea4d92722e80f6bc6))
* **deps:** update quarkus ecosystem to v3.36.2 ([1c17037](https://github.com/elixir-metatrack/api-server/commit/1c170379107c77bf52651c5c044e3a6c6f0fd472))
* **deps:** update quarkus ecosystem to v3.36.3 ([95c13f1](https://github.com/elixir-metatrack/api-server/commit/95c13f1f9978895b4445a38ef6f6a2e7d390ab08))
* **deps:** update quarkus ecosystem to v3.37.1 ([76f14e9](https://github.com/elixir-metatrack/api-server/commit/76f14e9a09b7d0893bba8332e52c762c77b57936))
* **deps:** update quarkus ecosystem to v3.37.3 ([57c9575](https://github.com/elixir-metatrack/api-server/commit/57c95750c485f2c87fbd7858b7879b577cd29416))
* **deps:** update quarkus ecosystem to v3.38.1 ([25d2167](https://github.com/elixir-metatrack/api-server/commit/25d21678ff4cb7c99cc724ad0da2e65e7df20015))
* fix file service logic to handle sample and assay pair check ([1168d6f](https://github.com/elixir-metatrack/api-server/commit/1168d6f9eec6cb1618a629192efb1140b862d00b))
* return empty list instead of null in AssayService ([b432ac0](https://github.com/elixir-metatrack/api-server/commit/b432ac0f867e4e8937627cc3dd0770eb8d2cb917))


### Documentation

* update README with sample vocabulary feature details and API usage ([685353d](https://github.com/elixir-metatrack/api-server/commit/685353d8625c7e66b87c326a2fc2385ee4b7793f))


### Tests

* add unit tests for sample vocabulary controllers, services, and CSV imports ([7c3026a](https://github.com/elixir-metatrack/api-server/commit/7c3026a03125554438c1c8d7d13eb689d6bdcaf7))


### Miscellaneous Chores

* **deps:** update actions/checkout action to v7 ([9da6fb8](https://github.com/elixir-metatrack/api-server/commit/9da6fb819479ffc0872c8850be38afca530efdac))
* **deps:** update dependency maven to v3.9.16 ([2d653db](https://github.com/elixir-metatrack/api-server/commit/2d653dbfd5be1e9ecf1675a1a4f572d975768dcc))
* **deps:** update dependency org.mockito:mockito-junit-jupiter to v5.23.0 ([54dbc5a](https://github.com/elixir-metatrack/api-server/commit/54dbc5a13308ff386032289ee1f39aae851e1973))
* **deps:** update maven plugins to v3.5.6 ([005c676](https://github.com/elixir-metatrack/api-server/commit/005c6760455fce6d5c336c294c75a39c37a710b3))
* **main:** release 0.1.1-SNAPSHOT ([47d8a84](https://github.com/elixir-metatrack/api-server/commit/47d8a84e1d4a036af696c3b204496f05b6f732e0))
