# Architecture Diagram

This view summarizes the current AffiliateLink Spring Boot modular monolith and its primary component dependencies. It is based on the source and build configuration inspected in the repository; no browser UI or external service integration was identified.

## Application Architecture

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart TD
    subgraph Clients["API Clients"]
        Client["Advertiser, Publisher, Admin"]
    end
    subgraph App["Spring Boot Modular Monolith"]
        Web["Spring MVC REST Controllers"]
        Auth["Spring Security and JWT"]
        subgraph Modules["Application Modules"]
            Profile["Profile"]
            Offer["Offer"]
            Affiliate["Affiliate"]
            Security["Security"]
        end
        Events["Spring Modulith Events"]
        Persistence["Spring Data JPA and Flyway"]
    end
    subgraph Data["Data Store"]
        Postgres[("PostgreSQL")]
    end

    Client -->|"HTTP and JSON"| Web
    Web -->|"authentication and authorization"| Auth
    Auth -->|"authorized request"| Modules
    Affiliate -->|"CampaignApi calls"| Offer
    Affiliate -->|"PublisherProfileApi calls"| Profile
    Offer -->|"AdvertiserProfileApi calls"| Profile
    Profile -->|"publishes ProfileSuspended"| Events
    Events -->|"listener pauses campaigns"| Offer
    Modules -->|"persistence operations"| Persistence
    Persistence -->|"SQL migrations and queries"| Postgres
```

### Technology Stack Summary

| Layer | Technology | Version | Purpose |
|---|---|---:|---|
| Language | Java | 17 | Application runtime and source |
| Framework | Spring Boot | 4.1.1 | Application setup and web runtime |
| Web | Spring MVC | Spring Boot managed | REST API controllers |
| Security | Spring Security, JJWT | Spring Boot managed, JJWT 0.12.6 | Stateless authorization and JWT handling |
| Module boundaries | Spring Modulith | 2.0.6 | Module APIs, dependency boundaries, and event listeners |
| Persistence | Spring Data JPA, Hibernate | Spring Boot managed | Entity persistence and repository access |
| Database | PostgreSQL | Not pinned in inspected project files | Relational application data |
| Schema management | Flyway | Spring Boot managed | PostgreSQL schema migrations |
| Build and packaging | Maven, WAR | Maven project; WAR packaging | Build and deployment artifact |

### Data Storage & External Services

PostgreSQL is the configured relational store, and Flyway applies the SQL migrations under `src/main/resources/db/migration/postgresql`. No cache, message broker, or third-party HTTP service was found in the inspected source and build files. Spring Modulith events are in-process application events, not an external broker.

### Key Architectural Decisions

- The application is a modular monolith with `profile`, `offer`, `affiliate`, and `security` packages; cross-module collaboration uses published APIs and an application event.
- JWT authentication is stateless and applied by Spring Security at the HTTP boundary.
- JPA entities and repositories own persistence; Flyway migrations define and evolve the PostgreSQL schema.

## Component Relationships

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart LR
    subgraph Presentation["Presentation"]
        cAffiliateCtrl["Affiliate controllers"]
        cOfferCtrl["Offer controllers"]
        cProfileCtrl["ProfileController"]
        cAuthCtrl["AuthController"]
    end
    subgraph Business["Business Logic"]
        cAffiliateSvc["Affiliate services"]
        cOfferSvc["Offer and campaign services"]
        cProfileSvc["Profile services"]
        cAuthSvc["Authentication services"]
        cCampaignApi["CampaignApi"]
        cPublisherApi["PublisherProfileApi"]
        cAdvertiserApi["AdvertiserProfileApi"]
        cSuspendedEvent["ProfileSuspended event"]
        cSuspendedListener["ProfileSuspendedListener"]
    end
    subgraph DataAccess["Data Access"]
        cAffiliateRepo["Affiliate repositories"]
        cOfferRepo["Offer repositories"]
        cProfileRepo["Profile repositories"]
        cTokenRepo["RefreshTokenRepository"]
    end
    subgraph Infrastructure["Infrastructure"]
        cSecurity["SecurityConfig and JWT filter"]
        cException["GlobalExceptionHandler"]
    end

    cAffiliateCtrl -->|"delegates"| cAffiliateSvc
    cOfferCtrl -->|"delegates"| cOfferSvc
    cProfileCtrl -->|"delegates"| cProfileSvc
    cAuthCtrl -->|"delegates"| cAuthSvc
    cAffiliateSvc -->|"queries and persists"| cAffiliateRepo
    cOfferSvc -->|"queries and persists"| cOfferRepo
    cProfileSvc -->|"queries and persists"| cProfileRepo
    cAuthSvc -->|"refresh token access"| cTokenRepo
    cAffiliateSvc -->|"campaign data and budget"| cCampaignApi
    cCampaignApi -->|"implemented by"| cOfferSvc
    cAffiliateSvc -->|"publisher lookup"| cPublisherApi
    cPublisherApi -->|"implemented by"| cProfileSvc
    cOfferSvc -->|"advertiser lookup"| cAdvertiserApi
    cAdvertiserApi -->|"implemented by"| cProfileSvc
    cProfileSvc -->|"publishes on suspension"| cSuspendedEvent
    cSuspendedEvent -->|"handled by"| cSuspendedListener
    cSuspendedListener -->|"pauses campaigns"| cOfferSvc
    cSecurity -.->|"protects endpoints"| cAffiliateCtrl
    cSecurity -.->|"protects endpoints"| cOfferCtrl
    cSecurity -.->|"protects endpoints"| cProfileCtrl
    cSecurity -.->|"protects endpoints"| cAuthCtrl
    cException -.->|"maps application errors"| cAffiliateCtrl
    cException -.->|"maps application errors"| cOfferCtrl
    cException -.->|"maps application errors"| cProfileCtrl
```

### Component Inventory

| Component | Layer | Type | Responsibility |
|---|---|---|---|
| Affiliate controllers | Presentation | REST controllers | Participation, click redirect, postback, and commission decision endpoints |
| Offer controllers | Presentation | REST controllers | Offer and campaign endpoints |
| ProfileController | Presentation | REST controller | Profile management endpoints |
| AuthController | Presentation | REST controller | Registration and authentication endpoints |
| Affiliate services | Business Logic | Services | Participation, click tracking, conversion, and commission behavior |
| Offer and campaign services | Business Logic | Services | Offer, campaign, payout, and budget behavior |
| Profile services | Business Logic | Services | Profile lifecycle and profile API implementations |
| Authentication services | Business Logic | Services | Login, JWT-related authentication, and refresh-token behavior |
| CampaignApi | Business Logic | Module API | Provides campaign state, payout data, and budget operations to affiliate |
| PublisherProfileApi | Business Logic | Module API | Provides publisher profile data to affiliate |
| AdvertiserProfileApi | Business Logic | Module API | Provides advertiser profile data to offer |
| ProfileSuspended event | Business Logic | Application event | Announces advertiser profile suspension |
| ProfileSuspendedListener | Business Logic | Event listener | Pauses active campaigns after advertiser suspension |
| Affiliate repositories | Data Access | Spring Data repositories | Persist participation, click, conversion, and commission records |
| Offer repositories | Data Access | Spring Data repositories | Persist offers, campaigns, and tags |
| Profile repositories | Data Access | Spring Data repositories | Persist profiles and role-specific profile records |
| RefreshTokenRepository | Data Access | Spring Data repository | Persist and query refresh-token records |
| SecurityConfig and JWT filter | Infrastructure | Security configuration and filter | Enforce stateless authentication and endpoint authorization |
| GlobalExceptionHandler | Infrastructure | Exception handler | Translate application exceptions into HTTP error responses |
