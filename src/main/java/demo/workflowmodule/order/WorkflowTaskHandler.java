package demo.workflowmodule.order;

import demo.workflowmodule.order.model.Order;
import io.vanillabp.spi.service.BpmnProcess;
import io.vanillabp.spi.service.WorkflowService;
import io.vanillabp.spi.service.WorkflowTask;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** The inbound port: the BPMS calls these methods for the service tasks of the process. */
@ApplicationScoped
@WorkflowService(
    workflowAggregateClass = Order.class,
    bpmnProcess = @BpmnProcess(bpmnProcessId = "order"))
public class WorkflowTaskHandler {

  @Inject
  Service orders;

  @WorkflowTask
  public void reserveStock(
      final Order order) {

    orders.reserveStock(order);

  }

  @WorkflowTask
  public void shipParcel(
      final Order order) {

    orders.shipParcel(order);

  }

}
