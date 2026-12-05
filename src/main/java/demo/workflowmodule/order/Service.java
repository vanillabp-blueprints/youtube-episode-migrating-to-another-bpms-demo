package demo.workflowmodule.order;

import java.util.UUID;

import demo.workflowmodule.order.model.Order;
import demo.workflowmodule.order.model.OrderRepository;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

/** The business code. Nothing here knows which BPMS runs the order. */
@Slf4j
@ApplicationScoped
@Transactional
public class Service {

  @Inject
  OrderRepository orders;

  @Inject
  Workflow workflow;

  /**
   * An order comes in every two seconds. The application starts it, so VanillaBP starts it in the
   * BPMS of the first priority. A timer start event in the model would fire in every BPMS which
   * holds the model, not only in the first.
   */
  @Scheduled(every = "2s", delayed = "4s")
  void placeOrder() {

    final var order = Order
        .builder()
        .id(UUID.randomUUID().toString().substring(0, 8))
        .build();

    workflow.orderPlaced(order);

    log.info("Order {} placed", order.getId());

  }

  public void reserveStock(
      final Order order) {

    order.setReservedBy(bpmsOf(order));

    log.info("Order {}: stock reserved, run by {}", order.getId(), order.getReservedBy());

  }

  public void shipParcel(
      final Order order) {

    log.info("Order {}: parcel shipped, run by {}", order.getId(), bpmsOf(order));

  }

  private String bpmsOf(
      final Order order) {

    // the id of a process definition is '<adapter id>#<id in the BPMS>'
    final var definitions = workflow.definitionsOf(order);
    return definitions.isEmpty() ? "?" : definitions.get(0).id().split("#")[0];

  }

}
