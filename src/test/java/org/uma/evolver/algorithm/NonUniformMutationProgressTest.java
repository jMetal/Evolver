package org.uma.evolver.algorithm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.uma.evolver.algorithm.agemoea.DoubleAGEMOEA;
import org.uma.evolver.algorithm.moead.DoubleMOEAD;
import org.uma.evolver.algorithm.mopso.BaseMOPSO;
import org.uma.evolver.algorithm.nsgaii.DoubleNSGAII;
import org.uma.evolver.algorithm.nsgaiii.DoubleNSGAIII;
import org.uma.evolver.algorithm.paes.DoublePAES;
import org.uma.evolver.algorithm.rdemoea.DoubleRDEMOEA;
import org.uma.evolver.algorithm.rvea.DoubleRVEA;
import org.uma.evolver.algorithm.smsemoa.DoubleSMSEMOA;
import org.uma.evolver.algorithm.ssmoea.DoubleSSMOEA;
import org.uma.evolver.parameter.ParameterSpace;
import org.uma.evolver.parameter.factory.DoubleParameterFactory;
import org.uma.evolver.parameter.factory.MOPSOParameterFactory;
import org.uma.evolver.parameter.yaml.YAMLParameterSpace;
import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.problem.Problem;
import org.uma.jmetal.problem.multiobjective.zdt.ZDT1;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

/**
 * The strength of the non-uniform mutation is {@code (1 - t / T)^b}, with t the current iteration
 * and b the perturbation. If t stays at 0, the perturbation has no effect.
 */
@DisplayName("The non-uniform mutation follows the progress of the algorithms")
class NonUniformMutationProgressTest {
  private static final int SIZE = 100;
  private static final int MAX_EVALUATIONS = 1000;
  private static final String WEIGHT_VECTORS = "resources/weightVectors";
  private static final String MUTATION =
      " --mutation nonUniform --mutationProbabilityFactor 1.0 --mutationRepairStrategy bounds"
          + " --nonUniformMutationPerturbation ";
  private static final String SBX =
      " --createInitialSolutions default --variation crossoverAndMutationVariation"
          + " --crossover SBX --crossoverProbability 0.9 --crossoverRepairStrategy bounds"
          + " --sbxDistributionIndex 20.0";
  private static final String TOURNAMENT = " --selection tournament --selectionTournamentSize 2";
  private static final String GA_TOURNAMENT =
      " --gaSelection tournament --selectionTournamentSize 2";
  private static final String POPULATION = " --algorithmResult population";
  private static final String OFFSPRING = " --offspringPopulationSize 100";
  private static final String ARCHIVE =
      " --algorithmResult externalArchive --archiveType unboundedArchive"
          + " --populationSizeWithArchive 20";

  private enum Case {
    NSGAII(SBX + TOURNAMENT + POPULATION + OFFSPRING),
    NSGAII_WITH_ARCHIVE(SBX + TOURNAMENT + ARCHIVE + OFFSPRING),
    NSGAIII(SBX + TOURNAMENT + POPULATION + OFFSPRING),
    SMSEMOA(SBX + " --gaSelection random" + POPULATION),
    AGEMOEA(SBX + TOURNAMENT + POPULATION + OFFSPRING + " --replacement agemoea"),
    RVEA(
        SBX
            + POPULATION
            + OFFSPRING
            + " --selection random --alpha 2.0 --fr 0.1 --replacement rvea"),
    MOEAD(
        SBX
            + POPULATION
            + " --neighborhoodSize 20 --maximumNumberOfReplacedSolutions 2"
            + " --aggregationFunction penaltyBoundaryIntersection --normalizeObjectives false"
            + " --pbiTheta 5.0 --subProblemIdGenerator randomPermutationCycle"
            + " --selection populationAndNeighborhoodMatingPoolSelection"
            + " --neighborhoodSelectionProbability 0.9"),
    RDEMOEA(
        SBX
            + TOURNAMENT
            + POPULATION
            + OFFSPRING
            + " --densityEstimator crowdingDistance --ranking dominanceRanking"
            + " --replacement rankingAndDensityEstimator --removalPolicy oneShot"),
    SSMOEA(
        SBX
            + GA_TOURNAMENT
            + POPULATION
            + " --densityEstimator crowdingDistance --ranking dominanceRanking"
            + " --replacement rankingAndDensityEstimator"),
    PAES(
        " --paesArchiveType crowdingDistanceArchive --algorithmResult paesArchive"
            + " --archiveSelectionProbability 0.0"),
    MOPSO(
        " --swarmSize 100 --algorithmResult leaderArchive --leaderArchive crowdingDistanceArchive"
            + " --swarmInitialization default"
            + " --velocityInitialization defaultVelocityInitialization"
            + " --velocityUpdate constrainedVelocityUpdate --c1Min 1.5 --c1Max 2.5 --c2Min 1.5"
            + " --c2Max 2.5 --globalBestInitialization defaultGlobalBestInitialization"
            + " --globalBestUpdate defaultGlobalBestUpdate"
            + " --positionUpdate defaultPositionUpdate"
            + " --globalBestSelection tournamentSelection --selectionTournamentSize 2"
            + " --perturbation frequencySelectionMutationBasedPerturbation"
            + " --frequencyOfApplicationOfMutationOperator 2"
            + " --inertiaWeightComputingStrategy randomSelectedValue"
            + " --randomInertiaWeightMin 0.1 --randomInertiaWeightMax 0.5"
            + " --velocityChangeWhenLowerLimitIsReached -1.0"
            + " --velocityChangeWhenUpperLimitIsReached -1.0"
            + " --localBestInitialization defaultLocalBestInitialization"
            + " --localBestUpdate defaultLocalBestUpdate");

    private final String parameters;

    Case(String parameters) {
      this.parameters = parameters;
    }

    private BaseLevelAlgorithm<DoubleSolution> algorithm() {
      Problem<DoubleSolution> problem = new ZDT1();
      return switch (this) {
        case NSGAII, NSGAII_WITH_ARCHIVE ->
            new DoubleNSGAII(problem, SIZE, MAX_EVALUATIONS, space("NSGAIIDouble.yaml"));
        case NSGAIII ->
            new DoubleNSGAIII(problem, SIZE, MAX_EVALUATIONS, space("NSGAIIIDouble.yaml"));
        case SMSEMOA ->
            new DoubleSMSEMOA(problem, SIZE, MAX_EVALUATIONS, space("SMSEMOADouble.yaml"));
        case AGEMOEA ->
            new DoubleAGEMOEA(problem, SIZE, MAX_EVALUATIONS, space("AGEMOEADouble.yaml"));
        case RVEA ->
            new DoubleRVEA(
                problem, SIZE, MAX_EVALUATIONS, WEIGHT_VECTORS, space("RVEADouble.yaml"));
        case MOEAD ->
            new DoubleMOEAD(
                problem, SIZE, MAX_EVALUATIONS, WEIGHT_VECTORS, space("MOEADDouble.yaml"));
        case RDEMOEA ->
            new DoubleRDEMOEA(problem, SIZE, MAX_EVALUATIONS, space("RDEMOEADouble.yaml"));
        case SSMOEA ->
            new DoubleSSMOEA(problem, SIZE, MAX_EVALUATIONS, space("SSMOEADouble.yaml"));
        case PAES -> new DoublePAES(problem, SIZE, MAX_EVALUATIONS, space("PAESDouble.yaml"));
        case MOPSO ->
            new BaseMOPSO(
                (ZDT1) problem,
                SIZE,
                MAX_EVALUATIONS,
                new YAMLParameterSpace("MOPSO.yaml", new MOPSOParameterFactory()));
      };
    }

    private static ParameterSpace space(String fileName) {
      return new YAMLParameterSpace(fileName, new DoubleParameterFactory());
    }
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(Case.class)
  @DisplayName("Given two perturbations, when run with the same seed, then the results differ")
  void givenTwoPerturbationsWhenRunWithTheSameSeedThenTheResultsDiffer(Case algorithm) {
    // Act
    double[][] low = run(algorithm, 0.1);
    double[][] lowAgain = run(algorithm, 0.1);
    double[][] high = run(algorithm, 0.9);

    // Assert
    assertEquals(Arrays.deepToString(low), Arrays.deepToString(lowAgain));
    assertNotEquals(Arrays.deepToString(low), Arrays.deepToString(high));
  }

  private static double[][] run(Case algorithm, double perturbation) {
    BaseLevelAlgorithm<DoubleSolution> configurable = algorithm.algorithm();
    configurable.parse((algorithm.parameters + MUTATION + perturbation).trim().split("\\s+"));
    JMetalRandom.getInstance().setSeed(1);
    Algorithm<List<DoubleSolution>> built = configurable.build();
    built.run();
    return built.result().stream().map(DoubleSolution::objectives).toArray(double[][]::new);
  }
}
