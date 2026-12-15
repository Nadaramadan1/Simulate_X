
<div align="center">

# ⚡ SIMULATE X

### DESKTOP SIMULATION & ANALYTICS PLATFORM

**Model. Simulate. Analyze. Optimize.**

A JavaFX-powered platform for modeling and analyzing real-world operational systems.

<br/>

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-007396?style=for-the-badge)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Status](https://img.shields.io/badge/Status-In%20Development-356AE6?style=for-the-badge)

<br/>

</div>

---

## ✨ What is SIMULATE X?

SIMULATE X is a desktop application that brings two simulation models into one interactive platform.

<table>
<tr>
<td width="50%" align="center">

### 🏦 Bank Simulation

Multi-channel customer service, queue management, and server performance analysis.

</td>
<td width="50%" align="center">

### 🚗 Car Dealer Simulation

Inventory management, replenishment policies, demand analysis, and profit optimization.

</td>
</tr>
</table>

---

## 🚀 Modules

### 01 — Bank Service Simulation

| Feature | Description |
|:--|:--|
| Customer Routing | Account service and cash service |
| Queue Management | Drive-in, inside teller, customer service |
| Performance | Waiting time, queue length, utilization |
| Analysis | Theoretical vs. experimental results |

**Input Distributions**

| Variable | Values | Probabilities |
|:--|:--|:--|
| Inter-arrival | 0, 1, 2, 3 | 0.15, 0.25, 0.25, 0.35 |
| Teller Service | 2, 3, 4 | 0.20, 0.30, 0.50 |
| Account Service | 4, 6, 8 | 0.20, 0.50, 0.30 |

### 02 — Car Dealer Inventory Simulation

| Feature | Description |
|:--|:--|
| Inventory | Maximum capacity: 10 cars |
| Showroom | Maximum capacity: 5 cars |
| Demand | Random daily customer demand |
| Replenishment | Configurable review period (N) |
| Profit Analysis | Revenue, holding expenses, order costs |
| Optimization | Compare different review periods |

**Key Parameters**

| Parameter | Value |
|:--|--:|
| Initial Inventory | 3 cars |
| Initial Showroom | 4 cars |
| Initial Pending Order | 5 cars |
| Theoretical Average Demand | 1.36 cars/day |
| Theoretical Average Lead Time | 1.85 days |
| Profit per Car | 10,000 LE |
| Holding Cost | 1,000 LE/car/day |
| Order Cost | 20,000 LE |

---

## 📊 Analytics & Visualization

- KPI summary cards
- Interactive simulation controls
- Daily simulation result tables
- Demand and sales charts
- Inventory and showroom level charts
- Daily net profit visualization
- Theoretical vs. experimental comparisons

<!-- Add screenshots after finalizing the GUI -->
<div align="center">


</div>

---

## 🛠️ Built With

| Technology | Usage |
|:--|:--|
| Java 21 | Core application and simulation logic |
| JavaFX | Desktop graphical interface |
| Maven | Dependency and build management |
| JavaFX CSS | UI styling |

---

## 📁 Project Structure

```text
Simulate_X/
│
├── src/
│   └── main/
│       ├── java/
│       │   ├── app/
│       │   ├── BankSimulation/
│       │   ├── InventorySimulation/
│       │   ├── common/
│       │   ├── gui/
│       │   └── statistics/
│       │
│       └── resources/
│           ├── css/
│           ├── images/
│           └── icons/
│
├── pom.xml
└── README.md
```

---

## ⚙️ Getting Started

### Prerequisites

- JDK 21
- Apache Maven
- IntelliJ IDEA (recommended)

### Clone the Repository

```bash
git clone <repository-url>
cd Simulate_X
```

### Run the Application

```bash
mvn clean javafx:run
```

---

## 🧪 Experiments

The platform supports experiments that explore how operational decisions affect system performance.

**Bank**
- Compare queue performance.
- Analyze waiting times and server utilization.
- Evaluate the impact of adding an employee.

**Car Dealer**
- Change the simulation horizon.
- Experiment with different review periods (N).
- Compare total net profit and shortage days.
- Identify the most profitable inventory policy.

---

## 🎓 Academic Context

| | |
|:--|:--|
| **University** | Cairo University |
| **Faculty** | Faculty of Computers and Artificial Intelligence |
| **Department** | Operations Research and Decision Support |
| **Course** | System Modeling and Simulation |
| **Course Codes** | DS331 / DS241 |

---

<div align="center">

### SIMULATE X

**Turning operational uncertainty into measurable insights.**

Built with ☕ Java & JavaFX

</div>
