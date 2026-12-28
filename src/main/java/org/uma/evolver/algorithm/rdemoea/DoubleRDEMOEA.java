package org.uma.evolver.algorithm.rdemoea;

import org.uma.evolver.algorithm.BaseLevelAlgorithm;
import org.uma.evolver.parameter.ParameterSpace;
import org.uma.evolver.parameter.catalogue.mutationparameter.DoubleMutationParameter;
import org.uma.evolver.parameter.catalogue.mutationparameter.MutationParameter;
import org.uma.jmetal.component.algorithm.EvolutionaryAlgorithm;
import org.uma.jmetal.problem.Problem;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

/**
 * Configurable implementation of the RDEMOEA algorithm for double-valued (real-coded) problems.
 *
 * <p>This class provides a highly customizable version of NSGA-II, supporting:
 * <ul>
 *   <li>Various selection strategies (e.g., tournament, random)</li>
 *   <li>Multiple crossover operators (e.g., SBX, BLX-Alpha, whole arithmetic)</li>
 *   <li>Different mutation approaches (e.g., uniform, polynomial, non-uniform)</li>
 *   <li>Optional external archive integration</li>
 * </ul>
 *
 * <p><b>Usage example:</b>
 * <pre>{@code
 * NSGAIIDouble algorithm = new NSGAIIDouble(problem, 100, 25000);
 * algorithm.parse(args);
 * EvolutionaryAlgorithm<DoubleSolution> nsgaii = algorithm.build();
 * nsgaii.run();
 * }</pre>
 *
 * <p>Non-configurable parameters such as the number of problem variables and, depending on the mutation
 * operator, the maximum number of iterations or perturbation value, are set automatically based on the
 * problem and algorithm configuration.
 *
 * @see MutationParameter
 */
public class DoubleRDEMOEA extends BaseRDEMOEA<DoubleSolution> {
  /**
   * Constructs an NSGAIIDouble instance with the given population size and a default parameter space.
   *
   * @param populationSize the population size to use
   */
  public DoubleRDEMOEA(int populationSize, ParameterSpace parameterSpace) {
    super(populationSize, parameterSpace);
  }


  /**
   * Constructs an NSGAIIDouble instance with the given problem, population size, and maximum number of evaluations.
   * Uses a default parameter space.
   *
   * @param problem the problem to solve
   * @param populationSize the population size to use
   * @param maximumNumberOfEvaluations the maximum number of evaluations
   */
  public DoubleRDEMOEA(
      Problem<DoubleSolution> problem, int populationSize, int maximumNumberOfEvaluations, ParameterSpace parameterSpace) {
   super(problem, populationSize, maximumNumberOfEvaluations, parameterSpace) ;
  }

  /**
   * Creates a new instance of NSGAIIDouble for the given problem and maximum number of evaluations.
   *
   * @param problem the problem to solve
   * @param maximumNumberOfEvaluations the evaluation budget
   * @return a new configured instance of NSGAIIDouble
   */
  @Override
  public BaseLevelAlgorithm<DoubleSolution> createInstance(
      Problem<DoubleSolution> problem, int maximumNumberOfEvaluations) {
    return new DoubleRDEMOEA(problem, populationSize, maximumNumberOfEvaluations, parameterSpace.createInstance());
  }

  /**
   * Sets non-configurable parameters that depend on the problem or algorithm configuration.
   * <p>
   * This method automatically sets:
   * <ul>
   *   <li>The number of problem variables for the mutation operator.</li>
   *   <li>The maximum number of iterations for non-uniform mutation.</li>
   *   <li>The perturbation value for uniform mutation.</li>
   * </ul>
   */
  @Override
  protected void setNonConfigurableParameters() {
    MutationParameter mutationParameter =
            (MutationParameter) parameterSpace().get("mutation");
    mutationParameter.addNonConfigurableSubParameter(
            "numberOfProblemVariables", problem.numberOfVariables());

    if (mutationParameter.value().equals("nonUniform")) {
      mutationParameter.addNonConfigurableSubParameter(
              "maxIterations", maximumNumberOfEvaluations / populationSize);
    }

    if (mutationParameter.value().equals("uniform")) {
      mutationParameter.addNonConfigurableSubParameter(
              "perturbationValue",
              parameterSpace.get("uniformMutationPerturbation"));
    }
  }

  /** Builds the algorithm, whose non-uniform mutation, if selected, follows its progress. */
  @Override
  public EvolutionaryAlgorithm<DoubleSolution> build() {
    return DoubleMutationParameter.followProgress(
        parameterSpace, super.build(), maximumNumberOfEvaluations);
  }
}
