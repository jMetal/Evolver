.. _changelog:

Changelog
=========

All notable changes to Evolver will be documented in this file.

3.1-SNAPSHOT
------------

Changed
~~~~~~~

- The non-uniform mutation follows the progress of the ten algorithms that can use it (``nonUniform``
  in the parameter spaces of NSGA-II, NSGA-III, MOEA/D, SMS-EMOA, AGE-MOEA, RVEA, RDEMOEA, SSMOEA,
  PAES and MOPSO). It always stayed in the first iteration, so its strength did not decrease during
  the run and ``nonUniformMutationPerturbation`` had no effect. The results of the configurations
  with ``nonUniform`` change, and the trainings of earlier versions explored that option with this
  error
- The reference fronts of ZCAT13 (from 2 to 10 objectives) and ZCAT16 (from 3 to 10) are exact: the
  generator of the authors of ZCAT gives wrong intervals for these problems. Between 12% and 17% of
  the points of those of ZCAT13 were not Pareto-optimal, and the fronts of both lacked some parts.
  The values of the indicators computed with the former files, in training and in validation, are
  not comparable. The fronts with 2, 3, 4 and 6 objectives are those of jMetal, and
  ``scripts/zcat_reference_fronts.py`` generates the others

3.0 (2026-12-03)
----------------

Changed
~~~~~~~

- Evolver depends on jMetal 8.0.1, whose ``RE41`` (car side impact) has continuous variables, as in
  the reference implementation of the RE suite. Before, it rounded its seven variables, so the
  problem became discrete and its reference front could not be reached: every population-based
  algorithm ended in the same front (IGD+ 0.249 with any seed). The results on ``RE41``, in training
  and in validation, are not comparable with those obtained with earlier versions of Evolver. The
  other changes of jMetal 8.0 (dynamic algorithms and problems, the FDA problems, the ``k`` of
  ``SPEA2Builder``) do not affect Evolver's algorithms or problems

2.7 (2026-11-23)
----------------

Added
~~~~~

- ``AsyncNSGAIIOptimizingNSGAIIForBenchmarkMW``, in ``example.training.constrained``: the
  asynchronous NSGA-II tuning NSGA-II, constraint-handling technique included, with five problems
  of the MW suite as training set. It uses the new parameter space
  ``NSGAIIDoubleConstrainedFixedSize.yaml``, ``NSGAIIDoubleConstrained.yaml`` with the population
  and the offspring fixed at 100
- ``ConstrainedEpsilon`` (CEP), usable in ``indicatorNames``: the EP of the feasible solutions, capped
  at 1, or 1 plus the least violation if there are none, so that ``SolveRunnerMain`` has, besides
  ICMOP, another indicator that takes the constraints into account. In a training it has the values
  of ``Epsilon``
- The violations of the solutions in ``cli.solving``, for problems with constraints:
  ``run-<i>/CV.csv``, aligned with ``FUN.csv``, and a last column, ``Violation``, in
  ``CURRENT_FRONT.csv``. Without constraints the files do not change
- ``FEASIBILITY_BY_PROBLEM.csv`` and, with ``writePopulation``,
  ``POPULATION_FEASIBILITY_BY_PROBLEM.csv``: the failed runs and the mean scaled violation of each
  configuration by training problem, in a training on problems with constraints
  (``ConstrainedIndicatorValue.FEASIBILITY_BY_PROBLEM``)

Changed
~~~~~~~

- Tutorial E12, "Problems with constraints", version 1.1: the training is measured again with
  jMetal 7.11, the feasible configurations are counted from ``POPULATION_FEASIBILITY.csv``, and it
  says how the other algorithms handle constraints
- The documentation of the evaluation on problems with constraints (``evaluation.rst``, tutorial E12
  and the Javadoc of ``ConstrainedIndicatorValue``) no longer says that the violation decides before
  the quality between configurations with the same number of failed runs: they are added. The
  values do not change

2.6 (2026-11-05)
----------------

Added
~~~~~

- NSGA-II handles problems with constraints when its parameter space has the new
  ``constraintHandling`` parameter: ``NSGAIIDoubleConstrained.yaml`` (``NSGAIIDouble.yaml`` plus
  that parameter), with its default configuration ``NSGAIIDoubleConstrainedDefault.txt``. The
  parameter takes one of the constraint-handling techniques of jMetal (``cdp``,
  ``violatedConstraints``, ``epsilonConstrained``, ``stochasticRanking``, ``pushPull``,
  ``selfAdaptivePenalty``), which ranks the population and is updated with the progress of the run;
  the bounded external archives then compare solutions with the constrained-domination principle
  (``ExternalArchiveParameter.getConstrainedExternalArchive``). Without the parameter NSGA-II does
  not change: with the same seed it gives the same fronts as before. The new package
  ``example.baselevel.constrained`` has its examples: Srinivas with the default technique
  (``cdp``), Tanaka with ``epsilonConstrained``, Osyczka2 with ``violatedConstraints``, and
  ``ConstrainedNSGAIIForLIRCMOP2Example``, on a problem whose feasible region is small

- SMS-EMOA handles problems with constraints as NSGA-II does: ``SMSEMOADoubleConstrained.yaml``
  (``SMSEMOADouble.yaml`` plus the ``constraintHandling`` parameter) and its default configuration
  ``SMSEMOADoubleConstrainedDefault.txt`` (``cdp``). The technique ranks the population in the
  replacement and is updated once per offspring, since SMS-EMOA is steady-state. Without the
  parameter SMS-EMOA does not change: with the same seed it gives the same fronts as before, with the
  Double, Binary and Permutation encodings

- AGE-MOEA and AGE-MOEA-II handle problems with constraints as NSGA-II does:
  ``AGEMOEADoubleConstrained.yaml`` (``AGEMOEADouble.yaml`` plus the ``constraintHandling``
  parameter) and its default configuration ``AGEMOEADoubleConstrainedDefault.txt`` (``cdp``). The
  environmental selection sorts the population with the ranking of the technique and the tournament
  compares its ranks. Without the parameter AGE-MOEA does not change: with the same seed it gives the
  same fronts as before

- NSGA-III handles problems with constraints as NSGA-II does: ``NSGAIIIDoubleConstrained.yaml``
  (``NSGAIIIDouble.yaml`` plus the ``constraintHandling`` parameter) and its default configuration
  ``NSGAIIIDoubleConstrainedDefault.txt`` (``cdp``). The ranking of the technique replaces the
  non-dominated sorting in the replacement and the tournament; the reference points and the niche
  distance do not change. Without the parameter NSGA-III does not change: with the same seed it
  gives the same fronts as before

- SSMOEA handles problems with constraints as NSGA-II does: ``SSMOEADoubleConstrained.yaml``
  (``SSMOEADouble.yaml`` plus the ``constraintHandling`` parameter) and its default configuration
  ``SSMOEADoubleConstrainedDefault.txt`` (``cdp``). Its ``ranking`` parameter takes the ranking of the
  technique (``dominanceRanking``) or the strength ranking with its comparator (``strengthRanking``),
  ``singleSolutionReplacement`` compares with the technique, and the technique is updated once per
  offspring. Without the parameter SSMOEA does not change: with the same seed it gives the same
  fronts as before

- RDEMOEA handles problems with constraints as NSGA-II does: ``RDEMOEADoubleConstrained.yaml``
  (``RDEMOEADouble.yaml`` plus the ``constraintHandling`` parameter) and its default configuration
  ``RDEMOEADoubleConstrainedDefault.txt`` (``cdp``, with the operators of the default configuration
  of NSGA-II). Its ``ranking`` parameter takes the ranking of the technique or the strength ranking
  with its comparator. Without the parameter RDEMOEA does not change: with the same seed it gives the
  same fronts as before, with the Double and Permutation encodings

- PAES handles problems with constraints: ``PAESDoubleConstrained.yaml`` (``PAESDouble.yaml`` plus
  the ``constraintHandling`` parameter, with the techniques that compare pairs of solutions:
  ``cdp``, ``violatedConstraints``, ``epsilonConstrained`` and ``pushPull``) and its default
  configuration ``PAESDoubleConstrainedDefault.txt`` (``cdp``). The technique compares the mutant
  with the current solution, as jMetal's ``PAESBuilder`` does with one, and the PAES archive keeps
  the constrained-domination principle (``PAESArchiveParameter.getConstrainedBoundedArchive``).
  Without the parameter PAES does not change: with the same seed it gives the same fronts as
  before, with the Double, Binary and Permutation encodings

- MOPSO handles problems with constraints: ``MOPSOConstrained.yaml`` (``MOPSO.yaml`` plus the
  ``constraintHandling`` parameter, with the techniques that compare pairs of solutions) and its
  default configuration ``MOPSOConstrainedDefault.txt`` (``cdp``). The technique decides whether a
  particle replaces its local best (jMetal's ``ConstraintHandlingLocalBestUpdate``), and the leader
  and external archives keep the constrained-domination principle. Without the parameter MOPSO does
  not change: with the same seed it gives the same fronts as before

- RVEA handles problems with constraints with ``RVEADoubleConstrained.yaml`` (``RVEADouble.yaml``
  with the ``rvea`` variant only, plus the ``constraintHandling`` parameter with the techniques that
  judge the violation of a single solution: ``cdp``, ``violatedConstraints``, ``epsilonConstrained``
  and ``pushPull``) and its default configuration ``RVEADoubleConstrainedDefault.txt`` (``cdp``). The
  selection of C-RVEA of jMetal judges feasibility and violation as the technique does
  (``EffectiveViolation``): ``cdp`` is C-RVEA itself. Without the parameter RVEA does not change and
  still rejects problems with constraints

- MOEA/D handles problems with constraints: MOEA/D does not rank its population, so the new
  ``subproblemUpdateCriterion`` parameter (``SubproblemUpdateCriterionParameter``) selects how a new
  solution replaces the solution of a subproblem, with the criteria of jMetal: ``feasibilityRules``
  (Deb's feasibility rules), ``improvedEpsilon`` (the improved epsilon method of Fan et al., 2019)
  and ``violationThreshold`` (the adaptive violation threshold). ``MOEADDoubleConstrained.yaml`` is
  ``MOEADDouble.yaml`` plus that parameter, with the default configuration
  ``MOEADDoubleConstrainedDefault.txt`` (``feasibilityRules``); the external archives then keep the
  constrained-domination principle. Without the parameter MOEA/D does not change: with the same
  seed it gives the same fronts as before, with the Double, Binary and Permutation encodings

- The diagnosis of feasibility of a training on problems with constraints: each evaluated
  configuration carries its runs without feasible solutions, its runs and their mean scaled
  violation (``ConstrainedIndicatorValue.FAILED_RUNS``, ``RUNS`` and ``MEAN_SCALED_VIOLATION``), which
  the training writes to ``FEASIBILITY.csv`` and, with ``writePopulation``,
  ``POPULATION_FEASIBILITY.csv``, with the rows of the indicator files; and its live plot draws the
  configurations with failed runs in red (``FeasibilityScatterPlot``, shared with
  ``ConstrainedFrontPlotObserver``). A training without constraints writes the same files as before

- ``ConstrainedMultiobjectiveIndicator`` (ICMOP), the indicator for constrained multiobjective
  optimization of Vodopija, Tušar and Filipič (IEEE TEVC 29(1), 2025), usable in ``indicatorNames``:
  minus the hypervolume of the feasible solutions that dominate the nadir point, or their distance
  to the region of interest, capped at a threshold, and the least violation plus the threshold when
  there are no feasible solutions. ``SolveRunnerMain`` gives it the violations of the solutions. It
  is jMetal's (``org.uma.jmetal.qualityindicator.impl``), released in jMetal 7.10
- Meta-optimization on problems with constraints: when the training set has a problem with
  constraints, the indicators of a run are computed on its feasible solutions, capped at a
  threshold, and the value of a configuration is ``6k + 2v + Q`` (``ConstrainedIndicatorValue``, a
  scheme of Evolver that takes the threshold of the indicator of Vodopija, Tušar and Filipič, IEEE
  TEVC 2025, to several runs and problems): ``k`` runs without feasible solutions, their mean scaled
  violation ``v``, and the mean quality ``Q``, so that fewer failed runs, then less violation, then
  better quality win. Until now the indicators of a run
  without feasible solutions were computed on its infeasible solutions. Without constraints the
  evaluation does not change (same values for a fixed seed)
- The problems with constraints of jMetal 7.9 are registered with short names, and their reference
  fronts (those of LIR-CMOP1-14 from jMetal 7.10) are in ``resources/referenceFronts``, named after the problem as Evolver-Studio expects:
  LIR-CMOP1-14, CF1-16, C-DTLZ (C1_DTLZ1, C1_DTLZ3, C2_DTLZ2, ConvexC2_DTLZ2, C3_DTLZ1, C3_DTLZ4),
  DAS-CMOP1-9, MW1-14, CRE21-25/31/32/51, RCM01-50 (CEC 2021) and the classical (Binh2, ConstrEx,
  Golinski, Osyczka2, Srinivas, Tanaka, Viennet4, Water) and engineering (CarSideImpact, GAA,
  ElectricMotor) problems, with the families ``Classical`` and ``Engineering``. Viennet4 and RCM17
  have no reference front. ``DescribeMain``'s ``problemCatalogue`` gives the ``numberOfConstraints``
  of every problem (0 for the problems without constraints)
- The reference front of RCM09, the only problem of the RCM suite without constraints
- ``ConstrainedFrontPlotObserver`` (``org.uma.evolver.util``), a live plot of the population of an
  algorithm with the feasible solutions in black and the infeasible ones in red, and the number of
  feasible solutions in its title; optionally, the reference front in gray and a pause after each
  update. The examples of ``example.baselevel.constrained`` use it
- ``example.training.constrained`` with ``AsyncNSGAIIOptimizingNSGAIIForProblemDASCMOP5``, the
  asynchronous NSGA-II tuning NSGA-II, constraint-handling technique included, for DASCMOP5 with
  ICMOP and EP, with the live plot of the meta-optimizer's front and the whole population written
  (``writePopulation``) to follow the configurations without feasible solutions
- Tutorial E12, "Problems with constraints" (intermediate level, ``ProblemsWithConstraintsTutorial``):
  NSGA-II with and without a constraint-handling technique on DASCMOP2 and DASCMOP5, measuring the
  runs with feasibility and ICMOP, how a configuration is evaluated on problems with constraints,
  and tuning NSGA-II, technique included, for DASCMOP5 while following the configurations without
  feasible solutions in the population of the meta-optimizer

Changed
~~~~~~~

- ``Srinivas.csv`` has no trailing comma in its lines, which made a reader that splits the lines by
  commas, such as Evolver-Studio, count three objectives instead of two
- Evolver depends on jMetal 7.9, which brings constraint-handling techniques
  (``org.uma.jmetal.util.constrainthandling``) and the components that apply them. Its NHV fails
  when the hypervolume of the reference front is not positive, as with the two-point fronts of the
  TSP instances, instead of giving the worst value to every configuration: with those fronts, use
  HV- (tutorial E9)
- Evolver depends on jMetal 7.10, whose fixes change the results of some configurations, so they
  are not comparable with those obtained with earlier versions of Evolver: the asynchronous
  NSGA-II as meta-optimizer (its tournament compared ranks that nobody computed, it evaluated the
  initial population twice and its ranking was wrong with ties); the ``hypervolumeArchive`` of the
  external archives and of PAES when configurations are evaluated in parallel threads (the
  hypervolume kept its state in static fields, so concurrent runs corrupted each other or failed);
  MOPSO with a linear inertia weight (``linearDecreasingValue``, ``linearIncreasingValue``), which
  did not follow the iterations; the ``CURRENT_TO_RAND_1_BIN`` and ``CURRENT_TO_RAND_1_EXP``
  variants of the DE crossover, which had no mutation; the ``boltzmann`` selection, which
  overflowed with low temperatures; the ``scatterSearch`` initial solutions; the
  ``selfAdaptivePenalty`` technique on CF9-CF16, which penalized the most violated solutions the
  least; and the problems LIR-CMOP1-14 and CF10, whose definitions are fixed
- Evolver depends on jMetal 7.11, which only adds ways to start algorithms from given solutions
  (the initial population of SMS-EMOA and MOEA/D, the initial solution of PAES and the initial
  solutions of the asynchronous genetic algorithms): results do not change
- Configurations evaluated in parallel threads (parallel meta-optimizers, the evaluation server
  with concurrent requests) no longer contend for jMetal's single random generator: each thread gets
  its own (jMetal's ``ThreadLocalRandomGenerator``). 40 runs of NSGA-II on 20 threads took 23 s, and
  now 1.3 s. A single thread of evaluations draws from the shared generator as before
- The unit tests run on Linux, macOS and Windows in the CI
- The meta-optimization problems build the indicators of each training problem once, with its
  reference front, and share them among all the evaluations, instead of building them for every
  run: setting the reference front of the normalized hypervolume computes its hypervolume, which
  took 3 to 7 s for the fronts of 10^4 points with three objectives (C3_DTLZ4, DASCMOP8) in every
  run. The evaluation of a configuration with 3 runs on ZDT1 and DTLZ2 (NHV, EP, IGD+, Spread) went
  from 12.6 s to 0.4 s, with the same values; the cost is now paid once, when the problem is
  created. An indicator must therefore be computable from several threads at once, as the ones
  that Evolver offers are
- The tutorials from E12 on are renumbered by one (E12, "Ablation", is now E13, and so on up to E21,
  "Language models in Evolver"), to make room for a new intermediate tutorial; their pages keep
  their names, so the links do not change. The entries of earlier versions in this changelog keep
  the old numbers
- A training no longer writes to an output directory that already has the results of another one
  (``METADATA.txt``, ``INDICATORS.csv``, ``CONFIGURATIONS.csv``, ``VAR_CONF.txt`` or the
  ``POPULATION_*`` files): it stops at the start with a message that names them. Until now the new
  results were appended to the old ones in the same files, and ``METADATA.txt`` kept describing the
  first run. Other files, such as ``status.yaml`` or ``request.yaml``, are allowed

Fixed
~~~~~

- SMS-EMOA, and SSMOEA with a replacement other than ``singleSolutionReplacement``, applied the
  differential evolution variation always to the solution at the first position of the population:
  nothing advanced the sequence that gives its index. The replacement now advances it, as jMetal 7.10
  does in NSGA-II-DE and SMS-EMOA-DE, so their results with that variation change
- The reference fronts of LIR-CMOP1-14 are the exact ones of jMetal 7.10: those of jMetal 7.9 do not
  correspond to the fixed definitions of these problems
- MOPSO with ``MOPSO.yaml`` can return an external archive: the space named the type of that archive
  ``archiveType``, while ``BaseMOPSO`` (and ``MOPSOReduced.yaml``) call it ``externalArchiveType``,
  so ``--algorithmResult externalArchive`` failed with "Parameter not found"
- The power-law mutation exponent of ``MOPSO.yaml`` and ``SMSEMOADouble.yaml`` starts at 0.1:
  jMetal's ``PowerLawMutation`` rejects 0
- ``ConfigurationFileReader`` reads absolute Windows paths, which made it throw
  ``InvalidPathException``, and finds the bundled configurations (``defaultConfigurations/*.txt``)
  on the classpath when Evolver runs from a jar outside the project directory
- A solve run no longer aborts on Windows when another process, such as Evolver-Studio, is reading
  ``CURRENT_FRONT.csv`` while it is replaced; the current front also marks infeasible solutions as
  dominated by the feasible ones
- A training or solve request that fails before its output directory exists, for instance because
  of a missing parameter, reports its error in ``status.yaml`` again: writing that file failed and
  the new exception hid the original one

2.5 (2026-10-15)
----------------

Added
~~~~~

- Language models (experimental), to open the research line of their use in automatic algorithm
  configuration and design: ``org.uma.evolver.meta.llm`` with ``LlmClient`` and two clients,
  ``OllamaClient`` (a local Ollama) and ``OpenAiCompatibleClient`` (any server of the OpenAI chat
  API), chosen with a YAML settings file whose API key comes from an environment variable;
  ``ConfigurationProposer``, which asks a model for configurations of a parameter space, validates
  them, retries the invalid ones once and logs every call (``LLM_CALLS.csv``); and
  ``ProposeConfigurationsMain``, which writes them to a file usable as ``initialConfigurations``.
  Tutorial E20, "Language models in Evolver", with a simple case study and research directions
- SMAC3 as a configurator of Evolver's algorithms: ``org.uma.evolver.smac.ConfigSpaceGenerator``
  writes a parameter space as a configuration space of ConfigSpace (conditions included, and the
  defaults of a default configuration if one is given), as ``IraceParameterDescriptionGenerator``
  does for irace, and ``scripts/smac/evolver_smac.py`` runs SMAC3 (two objectives with ParEGO) on the
  evaluation server, which gives it the parameter space, the problems and the indicators of its
  base-level file; ``--retrain-after`` sets how often SMAC3 refits its model. Tutorial E16, "Tuning
  with SMAC3", with its measured running time: SMAC3's sequential optimizer takes most of it when the
  runs are cheap, and Evolver documents it rather than changing it
- Reference fronts of the MaF problems with 3 objectives (``resources/referenceFronts/MaFxx.3D.csv``;
  only MaF08's existed): ``scripts/maf_reference_fronts.py`` writes them with the method of PlatEMO
  for this benchmark, and ``MaFReferenceFrontsIT`` checks them against the problems of jMetal
- ``KroBC100TSP`` and ``KroBD100TSP`` are registered (cli), now that jMetal reads their distance
  files
- ``initialConfigurations`` in a meta-optimizer configuration file (experimental): the initial
  population of the meta-optimizer starts from the configurations of one or more files (such as
  ``defaultConfigurations/NSGAIIDoubleDefault.txt``), and random ones up to its size. It works with
  every meta-optimizer and both encodings: ``ConfigurationEncoding`` encodes each configuration as a
  flat or a tree solution (the inverse of their decoding), and the meta-optimization problem returns
  them as its first solutions. ``METADATA.txt`` records the files
- The evaluation server, ``org.uma.evolver.cli.evaluation`` (``EvaluationServerMain
  start|status|stop|run``): a process that evaluates configurations of a base-level algorithm sent
  through a local HTTP API, as Evolver's training does, so that external configurators such as irace
  run their experiments without starting a Java virtual machine each. Tutorial E15's irace scenario
  can use it (``scenario-NSGAII-server.txt``, ``target-runner-server``; ``run.sh`` starts and stops
  the server when ``EVOLVER_SERVER`` names a base-level file)
- A stable command-line contract: the request, status and results files of ``cli.training`` and
  ``cli.solving`` and the manifest of ``DescribeMain`` only gain optional fields from 2.5 through
  3.x (see the Stability section of the CLI tools). The manifest starts with ``evolverVersion``,
  the version of the jar, so that clients such as Evolver-Studio check it without parsing the name
  of the file
- SPEA2 as a meta-optimizer with the tree encoding (``TreeSPEA2``, an RDEMOEA with strength ranking,
  k-nearest-neighbour density and sequential replacement, as the flat one), configured from
  ``SPEA2MetaTree.yaml``: ``algorithm: SPEA2`` with ``encoding: tree`` in the meta-optimizer
  configuration file (``MetaSPEA2TreeConfiguration.yaml``) fixes what defines SPEA2 (strength
  ranking, k-nearest-neighbour density) and sets the rest as for NSGA-II (the tree operators and
  the selection), plus the neighbourhood size of the density estimator (1 by default). ``DescribeMain`` reports
  ``supportsTree: true`` for it. Only SMPSO remains flat-only
- Tutorial E19, independent replications of a training: why a study needs 10, 15 or 30 replications
  of the meta-optimizer, running them by hand or on a slurm cluster, and analyzing them (convergence
  over replications, the best values of each one, the configuration to validate, and comparing two
  setups with the Wilcoxon test over their replications)
- ``TrainingRunnerMain --output-dir <dir>``: writes the results, ``status.yaml`` and
  ``results.yaml`` to that directory instead of the request's ``outputDirectory``, so that the
  replications of a training share one request file (``results/<study>/run01``, ``run02``, ...)
- ``scripts/training_replicas.py``: the best values and the chosen configuration of each replication
  of a study (``replicas.csv``, ``configurations/``), and a ``QualityIndicatorSummary.csv`` to
  compare studies with ``wilcoxon_pivot_tables.py`` and ``boxplots.py``
- ``scripts/slurm/``: ``submit_replicas.sh`` and ``train_replicas.sbatch``, a generic slurm job array
  for the replications of any training request (one task per replication; resubmitting runs only
  the missing ones)

Changed
~~~~~~~

- The advanced tutorials after E15 are renumbered to make room for E16, "Tuning with SMAC3": E16
  (CLI) is now E17, E17 (extending Evolver) is E18 and E18 (independent replications) is E19
- The default configurations of AGE-MOEA follow those of the variants of RVEA:
  ``AGEMOEADoubleDefault.txt`` is now the original AGE-MOEA (``--replacement agemoea``), and the
  new ``AGEMOEAIIDoubleDefault.txt`` is AGE-MOEA-II (``agemoeaII``), which the former held until now.
  Tutorial E6 uses the latter, so its results do not change
- AGE-MOEA and AGE-MOEA-II are told apart as the variants of RVEA are: the parameter that selects
  the variant is ``replacement`` (it was ``agemoeaVariant``), its values are ``agemoea`` and
  ``agemoeaII`` (it was ``agemoea2``), in ``AGEMOEADouble.yaml`` and in the parameter spaces and
  configuration files of AGE-MOEA as meta-optimizer (``replacement: agemoea``), and the algorithm is
  named after its variant (``AGE-MOEA`` or ``AGE-MOEA-II``). Configurations written for 2.x must
  rename the flag; an unknown value is now an error instead of falling back to AGE-MOEA. The
  examples ``AGEMOEA2ForDTLZ3Example`` and ``AGEMOEAZDT4Example``, which run AGE-MOEA-II, are now
  ``AGEMOEAIIForDTLZ3Example`` and ``AGEMOEAIIForZDT4Example``
- The arguments of the WFG problems are described in the manifest as ``numberOfPositionParameters``,
  ``numberOfDistanceParameters`` and ``numberOfObjectives`` (they were ``k``, ``l`` and ``m``), as
  the number of objectives of the other configurable families is named; arguments are still given by
  position, so requests do not change, and Evolver-Studio now recognizes the number of objectives
  of a WFG problem
- Evolver depends on jMetal 7.8. The angle density estimator of RDEMOEA and SSMOEA is jMetal's again
  (it gives 0.0 to a solution without density since 7.8), instead of Evolver's own lenient copy
- The flat SPEA2 meta-optimizer is configurable as NSGA-II is, like the tree one: strength ranking
  and the k-nearest-neighbour density estimator, which define SPEA2, are fixed, and the crossover,
  the mutation and the selection are set in the meta-optimizer configuration file
  (``SPEA2MetaDouble.yaml``, an RDEMOEA). Files without operators keep working: the registry gives
  them the operators of SPEA2 used until now (SBX, polynomial mutation, binary tournament).
  ``DescribeMain`` reports ``operatorParameterSpaceFile: SPEA2MetaDouble.yaml`` and no hardcoded
  flags for it
- The README, the home page and the introduction of the documentation present Evolver as research software for
  multi-objective meta-optimization: meant for experimental studies of meta-optimization as much as
  for its use, and evolving with that research
- Tutorial E18 gives the formulation of ``BiSphere`` and of its Pareto front as formulas, and notes
  that the class of a problem can also be generated with a generative AI tool from a description of
  the problem (for instance in LaTeX), with a similar problem of jMetal as an example, and that the
  generated code must be checked on a few points computed by hand

2.4 (2026-10-07)
----------------

Changed
~~~~~~~

- The tutorials are renumbered, consecutive and without gaps in the order of the index (Introductory,
  Intermediate, Advanced): the old E6 to E11 are E5 to E10, E17 is E11, E5 is E12 and E12 to E15 are
  E13 to E16. The files and directories that carried
  a number are named after the topic: ``tutorial-validation-request.yaml`` instead of
  ``tutorial-e9-request.yaml``, ``results/tutorial-validation`` instead of ``results/tutorial-e9``,
  and the figures of ``docs/figures/tutorials/`` (``validation-*.png``, ...). The entries of earlier
  versions below keep the numbers and names of their time
- The documentation uses the PyData Sphinx theme instead of the Read the Docs one: the whole
  table of contents of the site, with its sections, in the left sidebar of every page (the tutorials
  listed in order), the table of contents of the page on the right,
  a light and a dark mode, a wider reading column on wide screens, and a button to copy the code
  blocks. The requirements of the documentation (``docs/requirements-docs.txt``) pin the versions
  of Sphinx and of the theme; it builds with Python 3.11, as Read the Docs does

Added
~~~~~

- ``cli.training`` and ``cli.solving`` build 13 more base-level algorithms: NSGA-III, AGE-MOEA,
  SSMOEA and RDEMOEA (Double; RDEMOEA also Permutation), SMS-EMOA and PAES (Double, Binary and
  Permutation) and MOEA/D for binary and permutation problems. They are listed in
  ``DescribeMain``'s manifest, and ``BaseAlgorithmRegistry`` is one table that builds and lists them
  (see *Base-level algorithms* in ``docs/utilities/cli_tools.rst``). Each one runs a minimal
  training, and the ones with a default configuration run it through ``cli.solving``, in the
  integration tests
- Solve requests accept ``frontDelayMillis``: with ``frontFrequency``, the run pauses that long after
  writing each front, so that a GUI that polls the file sees every front even in a run that lasts a
  second (a quick algorithm on a small budget would otherwise end before the first poll). It is the
  display delay of jMetal's chart observers, and it slows the run down by that much for each front
- ``DescribeMain``'s manifest has a ``problemCatalogue``, which describes each problem with its
  family, its encoding, its dimensions and the arguments of its constructor (their names, types and
  defaults), next to ``problems``, which keeps the names. An external tool can filter the problems
  by the encoding of the algorithm and build the ``args`` of a problem. The binary problems ZDT5 and OneZeroMax and the
  multi-objective TSP instances (``EuclidAB300``, ``KroAB100TSP``, ``KroAC100TSP``, ...; not
  ``KroBC100TSP`` and ``KroBD100TSP``, which jMetal 7.7 points to files that do not exist) are
  registered with short names, and the examples and bundled base levels use them
- Tutorial E17, *Extending Evolver: your own problem and operator*
  (``docs/tutorials/extending_evolver.rst``, ``ExtendingTutorial``, ``BiSphere``): a problem of the
  user given by its class name, in a solve request and in a training, and how to add an operator to
  the catalogue, with a Gaussian mutation as an example that is not part of Evolver (its code, a test
  and a patch are in ``docs/tutorials/extending_evolver/``)
- Tutorial E16, *Automating Evolver with the CLI* (``docs/tutorials/automating_with_the_cli.rst``): the
  request, status and results files of ``cli.training`` and ``cli.solving``, ``DescribeMain``, what a
  failed or a killed run leaves behind, and a batch of requests run in parallel with the new script
  ``scripts/cli_batch.py``, which runs the default configuration of every algorithm of an encoding on
  some problems and tabulates the medians of their indicators
- Tutorial E14, *Tree versus flat encoding* (``docs/tutorials/tree_versus_flat_encoding.rst``,
  ``TreeEncodingTutorial``): the grammar of a parameter space, the inactive variables and the neutral
  mutations of the flat encoding measured on NSGA-II, and the training of tutorial E3 run with each
  encoding in the same time (``TutorialTimeTreeNSGAIIMetaSearch.yaml``)
- ``ConfigurationVariants`` (``org.uma.evolver.parameter``) derives a variant of a configuration by
  fixing some of its parameters, and keeps it valid for its parameter space: the parameters that the
  change deactivates are dropped, and those it activates take their value from a fallback
  configuration (usually the default one). It is the tool of an ablation study
- Tutorial E12, *Ablation: which components matter* (``docs/tutorials/ablation.rst``,
  ``AblationTutorial``): the ablation of the NSGA-II configuration tuned in tutorial E8, with a
  variant per component set back to its default value, validated with the protocol of E8. It replaces
  the planned tutorial on configurable components
- Tutorial E13, *Choosing the meta-optimizer* (``docs/tutorials/choosing_the_meta_optimizer.rst``):
  what the six meta-optimizers have in common and what sets them apart (operators, encodings,
  parallel evaluation and idle cores, when each one checks the time limit) and reasons to choose one
- Tutorial E9, *Problems without a reference front*
  (``docs/tutorials/problems_without_reference_front.rst``), which replaces the page on reference
  fronts (``docs/reference_fronts.rst``): what each indicator needs, estimating extreme points for
  the hypervolume and what goes wrong with bad ones, training with HV− and EP, and validating with a
  reference front built from the study, with the bi-objective TSP of tutorial E10

Fixed
~~~~~

- ``SMSEMOABinary.yaml`` offered ``latinHypercubeSampling`` and ``scatterSearch`` as the
  initialization of a binary problem, which only apply to real variables, so a training failed when
  the meta-optimizer sampled them: it only offers ``default`` now, as the other spaces of binary and
  permutation problems
- The ``angle`` density estimator of RDEMOEA and SSMOEA failed with ``The parameter 'object' is
  null`` in any configuration whose selection compares the population by density (a tournament, a
  ranking or a stochastic universal sampling): jMetal 7.7's ``AngleDensityEstimator`` throws for a
  solution whose density has not been computed, while the other estimators give it 0. Evolver's
  ``LenientAngleDensityEstimator`` does the same, until Evolver
  depends on jMetal 7.8, whose estimator gives 0 too
- A training or solve request whose problems have a different encoding from the algorithm's fails
  before running, with a message that names both encodings and suggests a problem of the right one
  (``Problem ZDT1 is Double-encoded, but the algorithm was configured with the Permutation
  encoding``). It used to end in the middle of the run with a ``ClassCastException`` that named
  jMetal's solution classes

Removed
~~~~~~~

- ``resources/estimatedReferenceFronts``, the estimated bounds of the RE and RWA problems (and of
  DTLZ1 with three objectives), from a failed experiment; nothing used them

2.3 (2026-10-05)
----------------

Added
~~~~~

- Solve requests (``cli.solving``) accept ``statusFrequency``: every that many evaluations
  ``status.yaml`` is updated while a run is in progress (``SolveProgressObserver``), counting the
  evaluations of all the independent runs, so that a GUI can show a progress bar. Absent, the status
  is updated only when a run ends, as before. Updating more often slows the run down: see
  ``docs/utilities/cli_tools.rst`` for the cost
- Solve requests accept ``frontFrequency``: every that many evaluations of a run, the non-dominated
  solutions of the run in progress are written to ``CURRENT_FRONT.csv`` in the output directory
  (``SolveFrontObserver``), overwriting the previous ones and removed when the runs end, so that a GUI
  can plot how the front evolves; with ``writePopulation: true`` the whole population is written
  instead, each solution marked as non-dominated or not. Written more often than every 100
  evaluations it slows the run down noticeably: see ``docs/utilities/cli_tools.rst``
- ``Spread`` and ``GeneralizedSpread`` can be used in the ``indicatorNames`` of training and solve
  requests (``IndicatorRegistry``), and are listed in ``DescribeMain``'s manifest. ``Spread``, Deb's
  diversity indicator, is defined only for two objectives: a request that uses it on a problem with
  any other number of objectives is rejected before the run starts
  (``IndicatorRegistry.checkApplicable``), suggesting ``GeneralizedSpread``
- ``IraceParameterDescriptionGenerator`` has a ``main`` that generates the irace parameter file of
  any parameter space: it takes the YAML file (bundled, or a file of your own) and the parameter
  factory that reads it (``Double``, ``Binary``, ``Permutation`` or ``MOPSO``), so it also covers the
  algorithms that had no generator (AGE-MOEA, NSGA-III, PAES, RVEA, SMS-EMOA and SSMOEA). It also
  gains ``description(ParameterSpace)``, which returns the text instead of printing it
- Tutorial E9, *Validating a configuration* (``docs/tutorials/validating_a_configuration.rst``,
  ``example.tutorial.ValidationTutorial``, ``tutorial-e9-request.yaml``): repeats with Evolver the
  study of Nebro et al. (GECCO 2019 Companion), NSGA-II tuned for the bi-objective WFG problems and
  validated against NSGA-II and SMPSO, to explain each analysis of a validation study. The
  configuration found is bundled in ``src/main/resources/tunedConfigurations/NSGAIIWFG2D.txt``
- NSGA-II for binary problems (``BinaryNSGAII``) can be tuned and run from the command line
  (``encoding: Binary`` in a training or solve request), and is listed in ``DescribeMain``'s
  manifest. Binary problems, such as ZDT5, are named by their class
- Default configurations of NSGA-II for binary and permutation problems
  (``defaultConfigurations/NSGAIIBinaryDefault.txt`` and ``NSGAIIPermutationDefault.txt``, the
  settings of jMetal's NSGA-II examples), and the exact Pareto front of ZDT5
  (``resources/referenceFronts/ZDT5.csv``)
- Tutorial E11, *Binary and permutation encodings*
  (``docs/tutorials/binary_and_permutation_encodings.rst``, ``example.tutorial.EncodingsTutorial``):
  NSGA-II tuned for ZDT5 and for the bi-objective TSP, validated against the default configurations
- Tutorial E6, *Designing your own parameter space* (``docs/tutorials/designing_parameter_spaces.rst``,
  ``example.tutorial.ParameterSpaceDesignTutorial``, ``tutorial-e6-request.yaml``): reducing and
  extending a space, the limits that the algorithms set, and the space of the GECCO 2019 irace study
  (``NSGAIIDoubleGECCO2019.yaml``, a new bundled parameter space) compared with the full one by
  validating the configurations found in each
- ``scripts/plot_parameter_space.py --stats`` prints the size of a parameter space: its parameters
  (the genes of the flat encoding), its structures (combinations of categorical values) and its depth
- Analysis scripts for validation studies, all reading jMetal's ``QualityIndicatorSummary.csv``:
  ``scripts/boxplots.py``, ``scripts/effect_size_tables.py`` (Vargha-Delaney A12),
  ``scripts/friedman_holm_tables.py`` (Friedman test and Holm's procedure with a control) and
  ``scripts/bayesian_plots.py`` (Bayesian sign test with a ROPE), with the shared
  ``scripts/study_summary.py``

Changed
~~~~~~~

- jMetal 7.7 instead of 7.6. ``Spread`` and ``GeneralizedSpread`` can be computed in parallel with
  the same instance and keep the order of the front; ``JMetalException`` keeps the message and the
  cause of the exception it wraps; the DE variant ``RAND_2_EXP`` is parsed by name, so
  ``DifferentialEvolutionCrossoverParameter`` no longer handles it apart; and ``MaF08`` has the
  decision space of the MaF test suite (``[-10000, 10000]``), the one of its reference front
  ``MaF08.3D.csv``, so ``RVEAGuide`` no longer sets it. Results on MaF08 obtained with earlier
  versions are not comparable with those of this one

Removed
~~~~~~~

- The package ``irace.generator``: its nine
  ``Irace<Algorithm><Encoding>ParameterDescriptionGenerator`` classes, one per parameter space, are
  replaced by the ``main`` of
  ``IraceParameterDescriptionGenerator`` (for instance, ``IraceParameterDescriptionGenerator
  NSGAIIDouble.yaml Double`` replaces ``IraceNSGAIIDoubleParameterDescriptionGenerator``), which
  moves to ``org.uma.evolver.irace`` and no longer has a type parameter, which it did not use

Fixed
~~~~~

- Errors explain what went wrong. A configuration that fails during a training names the problem,
  the cause and the configuration, in the exception and in ``status.yaml``; it used to say only
  what the failing component said. The operator parameters name the parameter that causes an
  error: a tournament larger than the population (``selectionTournamentSize``), a probability
  outside [0, 1] (``crossoverProbability``, ``mutationProbability``), a ``mutationProbabilityFactor``
  that gives a probability larger than 1 for the number of variables of the problem (with the valid
  range), an ``offspringPopulationSize`` of 0. Exceptions that wrap another one keep its message
  and its cause (with jMetal 7.7, whose ``JMetalException`` used to lose them, so they were
  ``null``). A failing
  configuration still makes the training fail, by design
- The binary mutation accepts a ``mutationProbabilityFactor`` of 0 (no mutation), which is in the
  range of the binary parameter spaces: it was rejected, which aborted a training whenever the
  meta-optimizer reached the bound of the range
- Each indicator gets its own copy of the normalized reference front in
  ``AbstractMetaOptimizationProblem``: the configurations are evaluated in parallel and share those
  fronts, and an indicator that sorts the reference front in place (jMetal's ``Spread``) corrupted
  it for the other threads
- The output of the tests no longer floods the build log: ``WriteExecutionDataToFilesObserver`` no
  longer logs ``EVAlS -> n`` at every checkpoint, ``new TrainingRunner(false)`` skips the evaluation
  progress log (the integration tests use it), the tests log only warnings
  (``src/test/resources/logging.properties``), and failsafe writes the output of the integration
  tests to ``target/failsafe-reports/*-output.txt``

2.2 (2026-10-02)
----------------

Added
~~~~~

- The meta-optimizers can be bounded by computing time, in minutes with decimals, instead of by
  meta-evaluations (the two limits are mutually exclusive): ``setMaxComputingTimeMinutes`` in
  ``MetaNSGAIIBuilder``, ``MetaSPEA2Builder``, ``MetaSMPSOBuilder``, ``MetaRandomSearchBuilder``,
  ``MetaAsyncNSGAIIBuilder`` and ``MetaAsyncGeneticAlgorithmBuilder``, and
  ``metaMaxComputingTimeMinutes`` in the meta-optimizer configuration files of ``cli.training``
  (flat and tree encodings, all the meta-optimizers). The condition is checked at the beginning of
  each generation, so the generation in progress is completed (the asynchronous meta-optimizers check
  it after every evaluation, once the initial population is evaluated); ``status.yaml`` gets
  ``maxComputingTimeMinutes`` and ``elapsedMinutes``
- ``AsyncNSGA-II`` supports the tree encoding in ``cli.training`` (``encoding: tree``): jMetal's
  ``AsynchronousMultiThreadedNSGAII`` on derivation trees, with subtree crossover and tree mutation
  (``AsyncNSGAIIMetaTree.yaml``; its selection and replacement are fixed by the algorithm), bounded
  by meta-evaluations or by computing time. Bundled configuration:
  ``MetaAsyncNSGAIITreeConfiguration.yaml``
- ``example.training.dtlz.AsyncNSGAIIOptimizingRVEAForProblemDTLZ3Minus``: the tree-encoded
  AsyncNSGA-II tuning RVEA on DTLZ3Minus for 5 minutes on 12 cores
- ``example.training.dtlz.AsyncNSGAIIOptimizingRVEAForBenchmarkDTLZMinus``: the same, tuning RVEA on
  DTLZ1Minus, DTLZ2Minus and DTLZ3Minus (inverted fronts) for 20 minutes on 18 cores
- Add :doc:`tutorial E17, budgets: evaluations or time <tutorials/budgets>`
  (``example.tutorial.BudgetsTutorial``, ``tutorial-e17-request.yaml``,
  ``TutorialTimeNSGAIIMetaSearch.yaml``): the two budgets of a training, and the training of E3
  stopped after two minutes, with how to read what the output files record about the stop
- Bundled example of a training bounded by computing time:
  ``MetaNSGAIIFlatComputingTimeConfiguration.yaml`` (60 minutes) and
  ``nsgaii-re3d-computing-time-request.yaml``
- ``METADATA.txt`` states the stopping condition of the meta-optimizer (``Max Evaluations`` or
  ``Max Computing Time``, and ``Stopping condition``) and, in its ``Execution`` section, the
  meta-evaluations performed; the runs of ``cli.training`` now write that section too, with the
  wall-clock time
- Each checkpoint of ``VAR_CONF.txt`` has, after ``# Evaluation: <n>``, the line
  ``# Time (min): <minutes>`` with the computing time of the meta-optimizer, whatever the stopping
  condition
- ``scripts/plot_training_convergence.py --x time`` plots the convergence over the computing time
  of the meta-optimizer (unit chosen from the length of the run; replications pooled on a common
  time grid), and ``scripts/plot_meta_population.py`` adds the time of each checkpoint to its
  panels. The times come from ``VAR_CONF.txt``; ``scripts/tests`` has their pytest tests
- Add the reference front of MaF08 with three objectives (``MaF08.3D.csv``), the image of its
  Pareto set (a triangle in the decision space), used by the RVEA guide
- Add the :ref:`algorithm guides <algorithm_guides>`, one per base-level algorithm, with where it
  works well and where it works poorly backed by an experiment; the first is the guide of
  :doc:`RVEA, RVEA* and iRVEA <algorithms/rvea>` (``example.algorithms.RVEAGuide``); the
  rest are planned
- Add the :doc:`NSGA-II guide <algorithms/nsgaii>` (``example.algorithms.NSGAIIGuide``): the
  standard version against the steady-state one on ZDT1, a crowding distance archive on ZDT4 and an
  unbounded archive on DTLZ2, with the spread of the fronts measured by the generalized spread
- RVEA can be tuned and run from the command line and Evolver-Studio: it is registered in
  ``BaseAlgorithmRegistry`` as ``RVEA`` (Double encoding), with the extra configuration
  ``weightVectorFilesDirectory`` as MOEA/D. Bundled requests: ``rvea-zdt1-dtlz2-request.yaml``
  (training on problems with two and three objectives) and ``rvea-dtlz2-request.yaml`` (solving)
- RVEA covers RVEA, RVEA* and iRVEA, as in jMetal 7.6's ``AutoRVEA``: the ``replacement``
  parameter of ``RVEADouble.yaml`` selects the variant, with ``alpha`` and ``fr`` (and, for iRVEA,
  ``numberOfSubregions``, ``lateStageFraction`` and ``epsilonKappa``) as its sub-parameters, and the
  mating ``selection`` (random or tournament) is configurable. ``RVEADoubleDefault.txt``,
  ``RVEAStarDoubleDefault.txt`` and ``IRVEADoubleDefault.txt`` hold the standard configuration of
  each variant, and ``IRVEADTLZ7Example`` runs iRVEA
- Add :doc:`tutorial E14, tuning with irace <tutorials/tuning_with_irace>`, which replaces the
  former irace page: generating irace's parameter file from a YAML parameter space, the target
  runner, the scenario, running irace, and applying the configuration it finds to the ZDT problems
  (``example.tutorial.IraceTutorial``)
- Add an analysis of ``TreeMutation`` with its open questions
  (distribution index, integer parameters with small ranges, ordinal parameters, mutation strength)
- Add a note that describes the comparison of irace with Evolver's meta-optimization as an open
  research line
- Add :doc:`tutorial E8, analyzing training results <tutorials/analyzing_training_results>`:
  the output files, convergence and population of a training run that tunes NSGA-II for ZDT1-6
  with five runs per configuration, choosing a configuration from its final front, and validating
  the candidates against the standard NSGA-II
- Add ``AbstractMetaOptimizationProblem.evaluateConfiguration``, which evaluates a configuration
  given as a configuration string exactly as the meta-optimizer evaluates its solutions
- Add :doc:`tutorial E7, training sets, indicators and budgets
  <tutorials/training_sets_indicators_budgets>`: tuning NSGA-II for DTLZ1-7 with a fifth of the
  validation budget, and validating the configuration found against NSGA-II, NSGA-III, MOEA/D,
  SMS-EMOA and AGE-MOEA on DTLZ1-7 and WFG1-9, with its validation study
  (``example.tutorial.TrainingSetsValidationTutorial``)
- Add the optional ``writePopulation`` field to training requests (and to ``TrainingRequest``):
  it also writes the whole population of the meta-optimizer at every checkpoint to
  ``POPULATION_INDICATORS.csv`` and ``POPULATION_CONFIGURATIONS.csv``, not only its non-dominated
  configurations; ``scripts/plot_meta_population.py`` plots it
- Add ``scripts/plot_median_fronts.py``, which plots the fronts with the median HV of each
  algorithm and problem of a jMetal validation study
- Add ``scripts/critical_difference_plots.py``, which draws critical difference plots (with SAES)
  of a jMetal ``QualityIndicatorSummary.csv``
- Add ``scripts/wilcoxon_pivot_tables.py``, which writes Wilcoxon pivot tables (with SAES) of a
  jMetal ``QualityIndicatorSummary.csv``, with the tuned configuration as pivot
- Add ``org.uma.evolver.cli.solving.SolveRunnerMain``, which runs a configurable algorithm, with a
  configuration given inline or as a file, on a problem, with several independent runs and
  reproducible seeds, and writes the fronts and quality indicators of each run (see
  :doc:`utilities/cli_tools`); ``DescribeMain`` adds the shape of its request
- Add :doc:`tutorial E4, Evolver in 10 minutes <quick_start>`, which replaces the former quick
  start: build Evolver, run a configurable algorithm, tune it with a short training run, and run it
  with the configuration found, all from the command line
- Add a test that loads every request file bundled under ``src/main/resources/cli/training``
- Add :doc:`tutorial E3, meta-optimization workflow <tutorials/meta_optimization_workflow>`:
  tuning NSGA-II for ZDT4 from Java and from the command line, choosing a configuration from the
  training results, and comparing its front with that of the default configuration
- Add ``scripts/plot_fronts.py``, which plots several labelled bi-objective fronts against a
  reference front
- Add ``scripts/plot_training_convergence.py``, which plots how each meta-objective of one or
  several training runs converges over the meta-evaluations (median and best-worst band at each
  checkpoint, and the meta-evaluation at which 95% of the improvement is reached)

Changed
~~~~~~~

- The time limit of the meta-optimizer (``metaMaxComputingTimeMinutes``) is introduced where
  ``metaMaxEvaluations`` first appears: the README example, the quick start (E4) and tutorial E3
  (v1.1). The discussion of the training budget of tutorial E7 moves to the new tutorial E17, and E7
  keeps the budgets of its case study
- The live front plot of ``cli.training`` (``frontPlotFrequency``) names the meta-optimizer and the
  base-level algorithm in its title, with the progress against the stopping condition:
  ``NSGA-II optimizing RVEA. Evaluations: 500 of 2000``, or, bounded by computing time,
  ``NSGA-II optimizing RVEA. Time: 12.3 of 60 min (500 evaluations)``; it showed only the
  meta-optimizer and the evaluations
- The error of a parameter space that lacks a parameter the algorithm requires (for example a
  top-level parameter removed from ``NSGAIIDouble.yaml``) now says that the space must define it and
  lists the defined parameters; the behaviour is unchanged: there are no default values
- ``DoubleRVEA`` no longer takes ``alpha`` and ``fr`` (they are parameters of the parameter
  space), builds the algorithm from jMetal's components instead of ``RVEABuilder`` (with the same
  result, which a test checks), and can read its reference vectors, for each problem, from a
  directory of weight vector files as MOEA/D does, so that it can be trained on problems with
  different numbers of objectives. ``offspringPopulationSize`` in ``RVEADouble.yaml`` takes the
  values of ``AutoRVEA`` (10 to 200)
- jMetal 7.6 instead of 7.5
- The flat encoding decodes integer parameters giving every integer of the range an interval of the
  same width: the upper bound was only decoded from the value 1.0 exactly, so it was almost never
  chosen (e.g. a tournament size of 10 in [2, 10])
- ``TreeMutation`` mutates categorical parameters with integer values, such as
  ``offspringPopulationSize``: they were never mutated (their node had no valid values), so the
  tree meta-optimizers only changed them through the initial population and crossover. They are
  mutated as nominal parameters: another value, chosen uniformly. ``GrammarConverter.validate``
  also checks their values
- ``TreeMutation`` always changes the tree: integer values are mutated on ``[lower - 0.5, upper +
  0.5]`` and rounded, and moved one unit if they do not change (with small ranges, such as the
  tournament size [2, 10], about three quarters of the mutations used to leave the value unchanged
  and spend a meta-evaluation on a copy of the parent); a double value at a bound, where half of the
  polynomial steps left it unchanged, is mutated again; categorical nodes with a single value are
  never selected
- The meta-optimizer configurations with the tree encoding (``MetaNSGAIITreeConfiguration.yaml``,
  ``MetaAGEMOEATreeConfiguration.yaml``) and ``TreeNSGAIIOptimizingNSGAIIForBenchmarkRE3D`` use a
  distribution index of 5 instead of 20 in ``TreeMutation``, for larger steps in the mutation of
  numeric parameters; the value is provisional and still to be studied
- The irace resources (``src/main/resources/irace``) are updated: irace 4.4.3 instead of 4.2.0,
  ``parameters-NSGAII.txt`` regenerated from the current ``NSGAIIDouble.yaml``, a scenario that
  runs ``org.uma.evolver.irace.AutoNSGAIIIraceHVEP`` (it referred to a class that no longer exists)
  on the ZDT problems with 8000 evaluations, and ``run.sh`` with a configurable number of cores
  (``N_CPUS``)
- The irace target runners ``AutoNSGAIIIraceHV`` and ``AutoNSGAIIIraceHVEP`` apply the seed irace
  passes (``--randomGeneratorSeed``), so that their experiments are reproducible
- The quick start of the README shows the command-line route and a meta-optimization example based
  on ``TrainingRunner`` and YAML configurations; the changelog is kept only in the documentation
- Tutorial E4 appears under the introductory tutorials in the sidebar of the documentation
- ``AsyncNSGAIIOptimizingNSGAIIForBenchmarkDTLZ`` and the bundled ``DTLZ3DNSGAIIBaseLevel.yaml``
  use NHV and EP as meta-objectives (instead of HV− and EP) and 10000 evaluations per problem
  (instead of 16000); the class uses 16 cores, writes the whole population of the meta-optimizer,
  writes to ``results/tutorial-e7/training``, and no longer calls ``System.exit`` at the end, so
  that its live plot stays open with the final population until the window is closed
- ``BaseAlgorithmRegistry``, ``ProblemRegistry``, ``ProblemSpec``, ``IndicatorRegistry`` and
  ``RunStatusWriter`` move from ``cli.training`` to ``org.uma.evolver.cli``, shared by the training
  and solving tools; request files and entry points do not change
- ``scripts/`` keeps only active, reusable scripts, and is no longer ignored by git; the Python
  dependencies (``scripts/requirements.txt``, ``environment.yml``) are trimmed to what they use
- The examples of ``example.baselevel.standard`` follow one structure: every value (problem,
  reference front, parameter space, population size, evaluations, configuration and observer
  frequencies) is a local variable at the start of ``main``, the configuration is a text block, and
  they all end by logging the time, the evaluations and the seed, writing ``VAR.csv``/``FUN.csv``
  and printing the quality indicators when there is a reference front. The ``new-baselevel``
  command describes the structure

Fixed
~~~~~

- The last checkpoint of ``VAR_CONF.txt``, ``INDICATORS.csv`` and ``CONFIGURATIONS.csv`` was written
  twice when the last meta-evaluation fell on a periodic checkpoint (for instance, 2000
  meta-evaluations with a write frequency of 50), because the final front is written once more at
  the end of the run. It is now written once, in both encodings
- RVEA's external archive (``algorithmResult`` = ``externalArchive``) was filled only with the
  final population, so it could not add any solution to it and the parameter had almost no effect.
  It is now fed with every evaluated solution, as in the other algorithms
  (``SequentialEvaluationWithArchive``), and ``DoubleRVEA.build()`` returns an
  ``EvolutionaryAlgorithm``
- ``BinarySMSEMOA`` and ``PermutationSMSEMOA`` could not be built from their parameter spaces: the
  algorithm reads the selection as ``gaSelection`` (renamed in ``SMSEMOADouble.yaml``), but
  ``SMSEMOABinary.yaml`` and ``SMSEMOAPermutation.yaml`` still called it ``selection``, and their
  parameter factories did not create it. The spaces now call it ``gaSelection``
- ``PermutationMOEAD`` could not be built from ``MOEADPermutation.yaml``, where the mutation is a
  global sub-parameter of the variation: ``PermutationVariationParameter`` now looks for it there
  as well, as ``BinaryVariationParameter`` does
- ``MOEADDTLZ2Example`` used ``MOEADDoubleFull.yaml``, renamed to ``MOEADDouble.yaml``, and
  ``SMSEMOABiObjectiveTSPExample`` used the binary space and operators on a permutation problem;
  the chart titles of ``MOPSOSMPSOZDT4Example``, ``SMSEMOAExample`` and
  ``RDEMOEASPEA2DTLZ2Example`` named another algorithm

Removed
~~~~~~~

- ``parameterSpaces/NSGAIIDouble.irace`` and ``parameterSpaces/MOEADouble.irace``, outdated and
  unused: the generators in ``org.uma.evolver.irace.generator`` produce irace's parameter files
- The experiment-specific analysis scripts ``analysis_A_hv_evolution/``,
  ``compare_moead_vs_paes.py`` and ``generate_cd_plots.py``
- The ``PAESvsMOEADValidation`` and ``PAESvsMOEADDTLZValidation`` examples, with their report
  script ``plot_paes_vs_moead_validation.py``

2.1 (2026-09-24)
----------------

Added
~~~~~
- Add a class (``ConfigurationFileReader``) to read algorithm configurations stored in text files
- Add a Python script for visualizing the progression of meta-level multi-objective optimization runs.
- Add permutation and binary base-level SMSEMOA
- Add configurable NSGA-III for double-encoded problems (``DoubleNSGAIII``)
- Add configurable AGE-MOEA for double-encoded problems (``DoubleAGEMOEA``)
- Add configurable PAES (Pareto Archived Evolution Strategy) for double-encoded problems
  (``DoublePAES``). Population size is fixed at 1. Variation is mutation-only (no crossover).
  The bounded archive size (``numberOfSolutionsToFind``) is fixed and passed via the constructor.
  Density archive types: ``crowdingDistanceArchive``, ``hypervolumeArchive``,
  ``spatialSpreadDeviationArchive``. A configurable ``archiveSelectionProbability`` chooses the
  mutation parent between the current solution and a random archive member (0.0 = classic PAES).
  Three new components: ``MutationOnlyVariation``, ``PAESSelection``, and ``PAESReplacement``.
  The initial solution is a single random solution (no configurable initialisation strategy,
  as population-diversity strategies are meaningless for a 1+1 ES).
  Parameter space defined in ``PAESDouble.yaml`` (13 parameters, 4 top-level).
- Add configurable SSMOEA (Steady-State MOEA) for double-encoded problems (``DoubleSSMOEA``).
  Supports two variation branches (crossover+mutation or differential evolution) and two
  replacement strategies (``rankingAndDensityEstimator`` or ``singleSolutionReplacement``).
  The offspring population size is fixed at 1. Parameter space defined in ``SSMOEADouble.yaml``
  (43 parameters, 6 top-level).
- Add ``singleSolutionReplacement`` to ``ReplacementParameter``, enabling one-to-one DEMO-style
  replacement based on dominance comparison
- Add AGE-MOEA as a meta-optimizer, for both the flat and the tree encodings
- Support NSGA-II, AGE-MOEA and Random Search as tree-encoding meta-optimizers
  (``TreeNSGAII``, ``TreeAGEMOEA``), configured from ``NSGAIIMetaTree.yaml``/``AGEMOEAMetaTree.yaml``
- Add ``cli.training``, a command-line training runner driven by YAML files
  (``TrainingRunnerMain``: a ``request.yaml`` referencing reusable base-level and meta-search
  configuration files, with progress reported in a status file) and ``DescribeMain``, a manifest
  of the algorithms, problems and indicators it can use. Supports the flat and tree encodings,
  Double and Permutation base-level algorithms, and any jMetal problem by class name
  (see :doc:`utilities/cli_tools`)
- Register SPEA2, SMPSO, Async NSGA-II and Random Search as ``cli.training`` meta-optimizers
- Add a Tutorials section to the documentation, with runnable code in the
  ``org.uma.evolver.example.tutorial`` package: :doc:`E1. Parameter spaces
  <tutorials/parameter_spaces>` and :doc:`E2. Base-level algorithms <tutorials/base_level_algorithms>`
- Add the Evolver logo (README, documentation sidebar and favicon)
- Add ``PackageLayeringTest``, which keeps the configurable core free of dependencies on the meta level
- Evolver-Studio, a companion Python/Streamlit application, builds on ``cli.training`` and
  ``DescribeMain`` to explore parameter spaces, launch and monitor training runs, and follow
  interactive tutorials (paired with the documentation's tutorials) without writing Java code

Changed
~~~~~~~

- Meta-optimizers always generate as many offspring as their population size and return their
  final population (never an external archive); ``offspringPopulationSize`` and
  ``metaOffspringSize`` are no longer configurable
- The default meta population size is 50 for every meta-optimizer and both encodings
- Tree-encoding meta-optimizer configuration files use operator flags, like the flat ones, and
  must declare the selection (``selection``, ``selectionTournamentSize``)
- JDK 21, the version used by the CI workflows, is the recommended JDK
- The Javadoc under ``docs/_static/javadoc`` is regenerated for 2.1-SNAPSHOT, and stale
  documentation pages (quick start, examples, parameter spaces, meta-optimizers, irace) are updated
- Separate the configurable core (``algorithm``, ``parameter``, ``util``) from the meta level:
  the derivation tree encoding, training sets and training output classes move to
  ``meta.encoding``, ``meta.trainingset`` and ``meta.output``, and meta-only algorithms to
  ``meta.algorithm``

Removed
~~~~~~~

- ``OutputResults`` (use ``ConsolidatedOutputResults``), ``TrainingSetRunner``,
  ``ExtremePointsEstimator``, ``EstimatedReferenceFrontGenerator``, ``SingleObjectiveWrapper``,
  ``ProbabilityParameter``, ``DifferentialEvolutionSelectionParameter`` and
  ``DoubleSelectionParameter``, which were not used

Fixed
~~~~~

- Fix a bug in class MOEADCommonParameterSpace
- Fix ``ReplacementParameter.getReplacement()`` to handle a null ``removalPolicy`` sub-parameter,
  defaulting to ``ONE_SHOT`` (required for steady-state configurations without a configurable
  removal policy)
- Restore ``crowdingDistanceArchive`` as a valid ``archiveType`` option in ``NSGAIIDouble.yaml``,
  alongside ``unboundedArchive``, ``spatialSpreadDeviationArchive``, ``knnDistanceArchive`` and
  ``angleArchive``
- Extend ``ExternalArchiveParameter`` (shared by NSGA-II, AGE-MOEA, MOEA/D, MOPSO, RDEMOEA, RVEA and
  SMS-EMOA) to build ``knnDistanceArchive`` and ``angleArchive`` instances; selecting either value
  previously threw ``JMetalException: Archive type does not exist`` at evaluation time
- Record the default meta population size, instead of 0, in ``METADATA.txt`` when a meta-search
  configuration omits it
- Fix stale ``NSGAIIDoubleFull.yaml`` references (renamed to ``NSGAIIDouble.yaml`` in a previous
  commit) in several base-level and validation example classes


2.0 (2025-09-09)
----------------

Added
~~~~~

- Documentation
- Examples

Changed
~~~~~~~

- Complete rewrite of the original Evolver framework
- New architecture for improved flexibility and maintainability
- Enhanced support for meta-optimization of multi-objective metaheuristics
- Improved documentation and examples
- The Docker images are not available for this version
- The GUI-based dashboard has been removed

Fixed
~~~~~

- Minor bug fixes and improvements

