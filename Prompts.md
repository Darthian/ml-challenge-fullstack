### Prompts
  Lets start with backend, do create the project so it could be dockered, create a readme file for backed with instructions to be runned. Start only with DataBase module first, this will be a hexagonal architecure project, so implement it as an adapter. For DB we will use a relational model running on SQL, do use hibernate and implement the profile funning logic so it will load an "on-memory" data set, create the .dll files to populate the DB on started, use the spring data configuration for that. Create a context.md file in the root project structure and store the sate of the project construction. Add basic structure for unit tests, and store this logic for next implementations.

  Following the requeriments from notes.md file loaded on context lets to implement the rest of features. 
  Backend functionalities: 

  It is needed to create a BFF implementation, create a Redis server using docker so it will run together with the backend microservice. Lets to create the docker configuration to run the redis server and the configurarion with springboot and the Transactional annotation to send the notification once the state of a question changes. Create an endpoint to update the state of a question. Then create the FrontEnd on Next JS with the basic cofiguration to run the UI, the structure to call the API for the other endpoints and the suscription to the Redis server. Create a Dashboard with the state of questions from the Seller that is logged in already, make the implementation to update the state of questions from the BFF once the value change following the logic from the Backend.

  Implement the entities for DB modue: User, Order, Question; So far there are two kind of users: OpsLeadership and Seller. Orders has different states(Acepted, inPreparation, Shipped, Delivered), with the date of creation, and only the address of the Buyer. Questions are linked to an order and must have a text body, the question could be linked or not to a product WITHIN the order and it has a life cycle (open, resolved, blocked). A Seller will have several Orders and Products.

  Implement a list of roles for sellers so a seller will be able to see only its own orders and not any from another seller, implement the spring security for this part, use the pattern and practices following principles AuthN, AuthZ, IDP, RBAC, ABAC, and do a simple authentication endpoint that will return the Oauth2 token.
  
  Create the endpoints using RESTful API principles and verbs. Create the endpoint and service logic for list the sellers' recent orders in verb GET, keep in mind that module for creationg order (sell products) is out of range, all data will be mocked as the sells are already done. In same verb add other service with query params for filter ther searching by status, date, buyerId. Each param should be optional.

  Create the endpoint to buyers can create the Questions on Orders. To create a Question a buyer doesn't need to authenticate him self. Within this feature it is necessary to clasify the prioirty before to store it within the DB, the idea is determine if the question is "Normal", "High Priority" or "Critical", if the result is "High Priority" or "Critical" the service will to send a message to an notification adapter. This adapter will be on charge of notificate tha there is a question with that priority, for this initial version the concrete way of notification is print a log, but in future the implementation will change to send an email message, slack or SMS. Also create the adapter with the interface and the first implementation.
  
  Since the seller will be logged in, create an endpoint to return metrics from it sells. These metrics will be: number of sells during last week, Orders per status. 

  Create and endpoint for Sellers to get information about its sells, add a pathparam for each one: Orders per status, top-selling products, average response time on buyer questions, revenue trend, unresolved-question. 

  Create an endpoint for OpsLeadership users, so they can see the list of Sellers and a calculated value that shows the health of each one. The health is calculated with numbers of orders of the respective Seller, the number of orders opened and classified as normal and low. So orders are low and its questios are clasificated as "High Priority" or "Critical" the health value will be low. 

  Create an endpoint for OpsLeadership users to list all orders with questions in state "open", the result also will return the name of Seller who owns those orders. To that endpoint add path paramameters, each of them will return oreders in different orders as per: order value, time waiting, product category, keywords.

  Refactor the Frontend project since it is writed on JavaScript Vanilla, change to typeScript due NextJS supports the project on that language.

  Lets to create 4 users in DB to be used on H2 in dev profile; 1 OpsLeadership user and 3 Seller users, set names as Seller1, Seller2, Seller3 and OpsLeadershipAdmin, create the passwors like Colombia123 for all in DB. Create the log in endpoint to authenticate the users in the BackEnd and create the page for authenticate in the Front end, set it as the main page in the UI and set the security validation in FrontEnd so each page will be accessed only by the correct rol, so the current dashboard is only accesible for Seller users. Then, create the other page for OpsLeadership users.
  
  In FrontEnd create a Dashboard to print graphs for the information taken from the controllers for OpsLeadership: the list of sellers and health and the list of orders with questions in state "open". Remember that acces is blocked by OauthTokens and only OpsLeadership are able to see it.

  In FrontEnd, in the dashboard for Sellers add graphs for Seller controller information about its sells, with the pathparams for: Orders per status, top-selling products, average response time on buyer questions, revenue trend, unresolved-question.

  Ar aa README.md file for each, Backend and FrontEnd with all the commands and steps to run each project. Keep in mind that backend needs to run the redis server, add the steps to run those with and without Docker. Also create a document structure in root folder in md format files so it works as a RAG to feed AI assistants to onboard people into the project.

  Within the documentation add Curls functions to call the BUyer controller to create questions, add curls to call the orders created, and curls to create new orders, this is to test the system and changes over questions and see changes over Dashboards. Update documets with this Curls. Creat 5 curls for each controller.

  In Seller Dashboard add a message that depending of what number is high it changes: if open questions is high -> "Como hacer que la linea suba? Atender todas las preguntas de tus clientes", Low number of sells -> "Como hacer que la linea suba? Pauta con nosotros", revenue trend is low -> "Como hacer que la linea suba? Sube videos sobre tus otros productos"