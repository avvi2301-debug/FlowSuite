# FlowSuite Architecture

The frontend is a responsive vanilla JavaScript application. The backend is Spring Boot with controller, service, repository, entity, DTO and security layers. H2 provides zero-configuration local development; MySQL is the production database target. JWT claims carry user, organization and role identifiers. A request filter establishes tenant context and revokes it after each request. Repositories filter tenant-owned resources by organization ID and mutating operations verify the entity belongs to the current tenant.
