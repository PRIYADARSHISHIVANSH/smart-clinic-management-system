

\# Smart Clinic Management System

\## MySQL Database Design



\### 1. Database Overview



Database Name: `smart\_clinic`



Database Management System: MySQL 8.0



The Smart Clinic Management System uses a relational database to manage doctors, patients, administrators, appointments, and prescriptions.



\### 2. Database Tables



\#### Doctor



| Column | Data Type | Description |

|---|---|---|

| doctor\_id | BIGINT AUTO\_INCREMENT | Primary key |

| name | VARCHAR(100) | Doctor name |

| email | VARCHAR(150) | Unique email |

| phone | VARCHAR(20) | Contact number |

| speciality | VARCHAR(100) | Medical speciality |

| password | VARCHAR(255) | Encrypted password |

| available\_times | JSON | Available appointment slots |



\#### Patient



| Column | Data Type | Description |

|---|---|---|

| patient\_id | BIGINT AUTO\_INCREMENT | Primary key |

| name | VARCHAR(100) | Patient name |

| email | VARCHAR(150) | Unique email |

| phone | VARCHAR(20) | Contact number |

| password | VARCHAR(255) | Password hash |

| date\_of\_birth | DATE | Patient date of birth |



\#### Appointment



| Column | Data Type | Description |

|---|---|---|

| appointment\_id | BIGINT AUTO\_INCREMENT | Primary key |

| doctor\_id | BIGINT | Foreign key referencing Doctor |

| patient\_id | BIGINT | Foreign key referencing Patient |

| appointment\_time | DATETIME | Appointment date and time |

| status | VARCHAR(30) | Appointment status, default BOOKED |



\#### Prescription



| Column | Data Type | Description |

|---|---|---|

| prescription\_id | BIGINT AUTO\_INCREMENT | Primary key |

| appointment\_id | BIGINT | Appointment reference |

| medication | TEXT | Prescribed medication |

| notes | TEXT | Additional medical notes |

| prescribed\_date | DATE | Prescription date |



\#### Admin



The Admin table stores administrator account information and supports administrator authentication and clinic management.



\### 3. Primary Keys



\- Doctor: doctor\_id

\- Patient: patient\_id

\- Appointment: appointment\_id

\- Prescription: prescription\_id



\### 4. Foreign Key Relationships



\- Appointment.doctor\_id references Doctor.doctor\_id.

\- Appointment.patient\_id references Patient.patient\_id.

\- Prescription.appointment\_id references Appointment.appointment\_id.



\### 5. Relationships



\- One doctor can have multiple appointments.

\- One patient can book multiple appointments.

\- Each appointment belongs to one doctor and one patient.

\- An appointment can have an associated prescription.



\### 6. Security



\- Passwords should be stored using secure password hashing.

\- Authentication uses JWT tokens.

\- Database credentials should be stored outside public source control.

\- Role-based access control protects restricted operations.



\### 7. Technologies



\- MySQL 8.0

\- Spring Boot

\- Spring Data JPA

\- Hibernate



