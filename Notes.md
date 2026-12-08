### Entities:
 # Buyers
    Information(Name, )
 # Sellers
    Catalogs
    Orders
      Limited Buyer information (address)
      Stages (Acepted, inPreparation, Shipped, Delivered)
      Date
    Questions
      Linked to an order and must have a text body
      The question could be linked or not to a product WITHIN the order
      It have a life cycle (open, resolved, blocked)


### Functionalities
  # Dashaboard
    It lists the seller's recent orders with the ability to filter or search (by status, date, buyer, etc).
    This should control the access by role of users; a seller will be able to see olny his/her data.
    It should include a small set of numbers that help a seller answer "how is my store doing this week?" and help Ops leadership get a quick read on a seller's health.
  # Interface for online store with different sellers
    Reactive, high contrast, high load speed, simple.
    A page where buyers can leave questions or comments on their orders.
    Sellers should be able to see questions on each order and reply through the frontend.
    Operations only will care about unresolved questions.
    Operatios needs a way to manage and receive questios sorted by importance. Create criteria to sort by order value, time waiting, product category, keywords, or something.
    When a question is classified as "High Priority" or "Critical" by my logic the system must trigger a notificacion (mock the notifications by logs).
  # A decopled and scalable notification system
    Implement a system for notification able to scalate, first it will be for slack, later for SMS, next something else.
  # Implement endpoints for metrics
    At least one endpoint that returns aggreagated metrics for a seller; Orders per status, top-selling products, average response time on buyer questions, revenue trend, unresolved-question backlogs.
    Surface at least two of those metrics in the frontend in whatever visual form. Look for answer the question "is the line going up or down?". Metric data does not need to be updated per second, but unresolved questions does. The Dashboard should help to Seller to decide what to do next as per the numbers per week. For this is needed to implement a Backend for Frontend solution.


    It is needed to implement a lazy load strategy to load dashboard.

    Do create a document structure in md files so it works as a RAG to feed AI assistants to onboard people into the project.


### Quality Attributes
  # The system must be elastic and reliable
    Implement a lambda or structure solution to attend picks of request in short time so the requests are stored in a FIFO queue, this in order to give time to scalable syste to create the machines without lose any.    
    Microservice implementation
    SpringCloud implmentation for Kubernetes approach (or ECS, ECR, Fargate implementation if AWS is used), the solution will be dockerized anyway-
    Implement a queue solution or message system for microservices, if all micros are in java could be java msg borker or do use SNS or SQS for an anostic solution if is AWS or just do use Kafka for a more wide alternative for other langueajes in future.
    The architecture should be decopled -> kubernetes + kafka are good options
    A cache system would be necessary, REDIS? and several cache levels?  
  # System MUST to manage the access
    Apply AuthN, AuthZ, IDP, RBAC, ABAC, OAuth2
  # Security concerns
    Implement a circuit breaker?
    The architecture of microservices should be isolated by network, it will need a APIGateway (or any NoAWS alternative)
    Implement Cloud front cache?
  # Store multimedia
    It is needed to store images for products in a high accesible place, define a S3 buckets logic, for any resources needed for sellers.
  # Concucrrency product selling system with threads strategy implemented on the API code
  # Running the system
    Implement a "on-memory" database strategy to preload data, a hibernate in dev profile to run.
  # Mantainable and sustentable system
    The project is a hexagonal design for be extended or replaced by modules in future.






