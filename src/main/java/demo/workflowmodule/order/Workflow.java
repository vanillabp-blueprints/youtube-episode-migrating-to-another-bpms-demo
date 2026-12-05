package demo.workflowmodule.order;

import java.util.List;

import demo.workflowmodule.order.model.Order;
import io.vanillabp.spi.process.ProcessDefinition;
import io.vanillabp.spi.process.ProcessService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/** The outbound port: what the business code asks of the workflow, never naming a BPMS. */
@ApplicationScoped
@Transactional
public class Workflow {

  @Inject
  ProcessService<Order> bpms;

  public void orderPlaced(
      final Order order) {

    bpms.startWorkflow(order);

  }

  public List<ProcessDefinition> definitionsOf(
      final Order order) {

    return bpms.getProcessDefinitions(order, null);

  }

}
