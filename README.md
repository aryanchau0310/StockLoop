# StockLoop — AI-Powered Surplus Inventory Rescue Network

<p align="center">
  <strong>Turn surplus stock into business opportunities.</strong>
</p>

<p align="center">
  An intelligent inventory rescue platform connecting local grocery and FMCG sellers with buyers to reduce inventory waste and recover business value.
</p>

---

## About StockLoop

StockLoop is an AI-assisted surplus inventory management and business-matching platform designed for local grocery shops and FMCG businesses.

Small retailers often hold excess inventory that may remain unsold or approach its expiry date. At the same time, nearby businesses may need those same products.

StockLoop bridges this gap by connecting sellers with potential buyers through inventory intelligence, demand matching, pricing insights and a structured offer-and-transfer workflow.

The platform combines deterministic Java business logic with AI-powered intelligence to make inventory circulation smarter, faster and more transparent.

## The Problem

Local grocery businesses face several inventory challenges:

- Excess stock that remains unsold.
- Products approaching expiry.
- Difficulty identifying nearby buyers with relevant demand.
- Limited visibility into competitive pricing.
- Manual negotiation and coordination between businesses.
- Lost revenue and avoidable inventory waste.

Traditional inventory systems primarily track stock. StockLoop goes further by helping businesses identify opportunities to redistribute surplus inventory.

## Our Solution

StockLoop provides a shared platform where sellers can list surplus inventory and buyers can discover relevant stock.

### Key Features

**1. Seller Dashboard**
- Add and manage products and inventory.
- Track available and surplus quantities.
- Monitor inventory conditions and expiry dates.
- View inventory intelligence and business insights.

**2. Buyer Dashboard**
- Create product demand records.
- Discover matching surplus inventory.
- Compare available offers.
- Initiate purchase offers with sellers.

**3. Intelligent Matching Engine**
- Matches seller inventory with buyer demand.
- Evaluates product relevance, quantity, availability and pricing.
- Helps identify potential inventory rescue opportunities.

**4. AI-Powered Inventory Intelligence**
- Inventory risk analysis.
- Pricing recommendations.
- Demand insights.
- Match explanations.
- AI-generated recommendations supported by application data.

**5. Offer Management**
- Buyers can submit purchase offers.
- Sellers can accept, reject or counter offers.
- Buyers can respond to counteroffers.
- Offer status is tracked throughout the process.

**6. Transfer Management**
- Seller and buyer confirmation workflow.
- Inventory updates after transfer completion.
- Inventory movement tracking for accountability.

**7. Role-Based Access**
- Separate seller, buyer and administrator experiences.
- JWT-based authentication.
- Protected APIs and role-based authorization.

## How It Works

1. A seller registers and adds products to the platform.
2. The seller identifies available surplus inventory.
3. A buyer registers and submits product demand.
4. StockLoop identifies relevant inventory matches.
5. The buyer submits an offer.
6. The seller accepts, rejects or proposes a counteroffer.
7. Both parties confirm the transfer.
8. The system updates inventory and records the movement.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| Frontend | HTML5, CSS3, JavaScript |
| Database | MySQL 8 |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| AI Integration | Adaption AI API |
| Build Tool | Maven |
| Development IDE | Eclipse |

## Architecture

```text
              STOCKLOOP PLATFORM
                      |
          +-----------+-----------+
          |                       |
     Seller Portal           Buyer Portal
          |                       |
          +-----------+-----------+
                      |
              Spring Boot Backend
                      |
       +--------------+--------------+
       |              |              |
   Inventory       Matching       Offer &
   Management      Engine         Transfer
       |              |              |
       +--------------+--------------+
                      |
              AI Intelligence Layer
                      |
                  MySQL DB
```

## AI and Business Logic

StockLoop uses a hybrid intelligence approach.

**Java Business Logic**
- Inventory validation.
- Surplus quantity validation.
- Product and demand matching.
- Offer lifecycle management.
- Stock reservation and transfer updates.
- Transaction and inventory consistency.

**AI Intelligence**
- Inventory risk explanations.
- Pricing insights.
- Demand analysis.
- Match explanations and recommendations.

AI is used as an intelligence and recommendation layer. Critical inventory updates and transaction decisions remain controlled by backend business rules.

## Database

StockLoop uses MySQL to store application data, including:

- Users and shops.
- Products and inventory.
- Buyer demand records.
- Rescue matches.
- Offers and transfers.
- AI recommendations.
- Inventory movement history.

A database export is included in the `database/` directory.

## Getting Started

### Prerequisites

- Java 21 or later.
- Maven.
- MySQL 8.
- An Adaption AI API key for AI-powered features.

### 1. Clone the Repository

```bash
git clone https://github.com/aryanchau0310/StockLoop.git
cd StockLoop
```

### 2. Create the Database

Open MySQL and run:

```sql
CREATE DATABASE stockloop;
```

To import the provided database export:

```bash
mysql -u root -p stockloop < database/stockloop.sql
```

### 3. Configure Environment Variables

Configure your database credentials, JWT secret and AI API key through environment variables.

Example:

```text
DB_URL=jdbc:mysql://localhost:3306/stockloop
DB_USERNAME=root
DB_PASSWORD=your_password
JWT_SECRET=your_secure_secret
ADAPTION_API_KEY=your_api_key
```

Use the environment variable names expected by your application configuration.

### 4. Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or build the application:

```bash
mvn clean package
```

The application runs locally at:

```text
http://localhost:8080
```

## Security

- JWT-based authentication.
- Role-based API authorization.
- Protected application endpoints.
- Server-side validation of inventory and transaction data.
- API credentials configured outside source control.

## Project Structure

```text
StockLoop/
├── database/
│   └── stockloop.sql
├── src/
│   └── main/
│       ├── java/com/stockloop/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── enums/
│       │   ├── exception/
│       │   ├── repository/
│       │   ├── security/
│       │   └── service/
│       └── resources/
│           ├── static/
│           └── application.properties
├── pom.xml
├── .gitignore
└── README.md
```

## Social Impact

StockLoop aims to create value beyond conventional inventory tracking.

- Helps small retailers recover value from surplus stock.
- Encourages better utilization of existing inventory.
- Connects local businesses through demand-driven matching.
- Can help reduce avoidable product waste.
- Supports a more connected local commerce ecosystem.

## Future Scope

- Location-aware business matching.
- More advanced demand forecasting.
- Automated expiry-risk prioritization.
- Digital invoices and transaction records.
- Delivery and logistics coordination.
- Analytics for multi-store businesses.
- Expansion to additional retail and FMCG categories.

## Hackathon Project

**Project:** StockLoop  
**Hackathon:** Rack It Up  
**Category:** Local Business & Commerce  
**Developer:** Aryan Chaudhary

---

**StockLoop — Turn surplus stock into business opportunities.**
