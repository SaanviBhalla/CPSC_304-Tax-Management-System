DROP TABLE IncomeTax_Gets_Pay        CASCADE CONSTRAINTS;
DROP TABLE ProjectReport_Manages_Has CASCADE CONSTRAINTS;
DROP TABLE Project_Commences         CASCADE CONSTRAINTS;
DROP TABLE Organisation2             CASCADE CONSTRAINTS;
DROP TABLE Organisation1             CASCADE CONSTRAINTS;
DROP TABLE Individual2               CASCADE CONSTRAINTS;
DROP TABLE Individual1               CASCADE CONSTRAINTS;
DROP TABLE Assets_Have               CASCADE CONSTRAINTS;
DROP TABLE TaxPayer_Has_ResideIn_Governs3 CASCADE CONSTRAINTS;
DROP TABLE TaxPayer_Has_ResideIn_Governs2 CASCADE CONSTRAINTS;
DROP TABLE TaxPayer_Has_ResideIn_Governs1 CASCADE CONSTRAINTS;
DROP TABLE RegionType                CASCADE CONSTRAINTS;
DROP TABLE Government                CASCADE CONSTRAINTS;
DROP TABLE TaxBracket                CASCADE CONSTRAINTS;

CREATE TABLE TaxBracket (
                            bracketTier VARCHAR(30) PRIMARY KEY,
                            MaxAmount INTEGER
);

INSERT INTO TaxBracket (bracketTier, MaxAmount) VALUES ('TaxExempted', 20000);
INSERT INTO TaxBracket (bracketTier, MaxAmount) VALUES ('Low', 40000);
INSERT INTO TaxBracket (bracketTier, MaxAmount) VALUES ('Medium', 70000);
INSERT INTO TaxBracket (bracketTier, MaxAmount) VALUES ('High', 999999);


CREATE TABLE Government (
                            country VARCHAR(30) PRIMARY KEY,
                            Budget FLOAT,
                            password VARCHAR(15) default 'password123'
);

INSERT INTO Government (country, Budget, password) VALUES ('Canada', 350000000000.00, 'Canada123');
INSERT INTO Government (country, Budget, password)  VALUES ('USA', 4500000000000.00, 'USA123');
INSERT INTO Government (country, Budget, password) VALUES ('Germany', 1500000000000.00, 'Germany123');
INSERT INTO Government (country, Budget, password) VALUES ('France', 1200000000000.00, 'France123');
INSERT INTO Government (country, Budget, password) VALUES ('Japan', 3000000000000.00, 'Japan123');



CREATE TABLE RegionType (
                            tier VARCHAR(30) PRIMARY KEY,
                            Multiplier FLOAT
);

INSERT INTO RegionType (tier, Multiplier) VALUES ('1', 1.5);
INSERT INTO RegionType (tier, Multiplier) VALUES ('2', 1.25);
INSERT INTO RegionType (tier, Multiplier) VALUES ('3', 1);


CREATE TABLE TaxPayer_Has_ResideIn_Governs1 (
                                                Income FLOAT PRIMARY KEY,
                                                bracketTier VARCHAR(30) NOT NULL,
                                                FOREIGN KEY (bracketTier) REFERENCES TaxBracket(bracketTier)
);

INSERT INTO TaxPayer_Has_ResideIn_Governs1 (Income, bracketTier) VALUES (15000.00, 'TaxExempted');
INSERT INTO TaxPayer_Has_ResideIn_Governs1 (Income, bracketTier) VALUES (35000.00, 'Low');
INSERT INTO TaxPayer_Has_ResideIn_Governs1 (Income, bracketTier) VALUES (55000.00, 'Medium');
INSERT INTO TaxPayer_Has_ResideIn_Governs1 (Income, bracketTier) VALUES (85000.00, 'High');
INSERT INTO TaxPayer_Has_ResideIn_Governs1 (Income, bracketTier) VALUES (250000.00, 'High');


CREATE TABLE TaxPayer_Has_ResideIn_Governs2 (
                                                TaxFiledStatus INTEGER PRIMARY KEY,
                                                Fine FLOAT
);

INSERT INTO TaxPayer_Has_ResideIn_Governs2 (TaxFiledStatus, Fine) VALUES (1, 0.00);
INSERT INTO TaxPayer_Has_ResideIn_Governs2 (TaxFiledStatus, Fine) VALUES (0, 500.00);


CREATE TABLE TaxPayer_Has_ResideIn_Governs3 (
                                                tpID INTEGER PRIMARY KEY,
                                                Income FLOAT,
                                                Name VARCHAR(80),
                                                TaxFiledStatus INTEGER,
                                                tier VARCHAR(30) NOT NULL,
                                                IncomePercent FLOAT,
                                                country VARCHAR(30) NOT NULL,
                                                FOREIGN KEY (country) REFERENCES Government(country) ON DELETE CASCADE,
                                                FOREIGN KEY (tier) REFERENCES RegionType(tier)
);

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (1, 18000.00, 'Alice Smith', 1, '1', 5.5, 'Canada');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (2, 42000.00, 'Bob Johnson', 0, '2', 12.0, 'Canada');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (3, 76000.00, 'Carlos Reyes', 1, '3', 18.3, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (4, 25000.00, 'Dana Lee', 0, '2', 7.0, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (5, 102000.00, 'Eva Zhang', 1, '3', 22.5, 'Germany');


CREATE TABLE Assets_Have (
                             tpID INTEGER NOT NULL,
                             assetID INTEGER,
                             Utilized INTEGER,
                             Cost FLOAT,
                             PRIMARY KEY (tpID, assetID),
                             FOREIGN KEY (tpID) REFERENCES TaxPayer_Has_ResideIn_Governs3(tpID) ON DELETE CASCADE
);

INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (1, 101, 1, 15000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (1, 102, 0, 8000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (2, 201, 1, 12000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (3, 301, 0, 25000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (5, 501, 1, 40000.0);


CREATE TABLE Individual1 (
                             DateOfBirth DATE  PRIMARY KEY,
                             isTaxable INTEGER
);

INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES ('15-JAN-2015', 1);
INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES ('22-MAR-1980', 1);
INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES ('25-JUL-2007', 0);
INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES ('10-DEC-2015', 0);
INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES ('05-JAN-2006', 1);


CREATE TABLE Individual2 (
                             tpID INTEGER PRIMARY KEY,
                             DateOfBirth DATE,
                             Profession VARCHAR(80),
                             FOREIGN KEY (tpID) REFERENCES TaxPayer_Has_ResideIn_Governs3(tpID) ON DELETE CASCADE
);

INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (1, '15-JUN-2000', 'Software Engineer');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (2, '23-NOV-1985', 'Teacher');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (3, '02-AUG-1990', 'Accountant');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (4, '10-JAN-1999', 'Nurse');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (5, '30-MAR-2003', 'Freelancer');


CREATE TABLE Organisation1 (
                               isTaxExempt INTEGER,
                               Sector VARCHAR(30) PRIMARY KEY
);

INSERT INTO Organisation1 (isTaxExempt, Sector) VALUES (1, 'nonprofit');
INSERT INTO Organisation1 (isTaxExempt, Sector) VALUES (0, 'public');
INSERT INTO Organisation1 (isTaxExempt, Sector) VALUES (0, 'private');


CREATE TABLE Organisation2 (
                               tpID INTEGER PRIMARY KEY,
                               Sector VARCHAR(30)
);

INSERT INTO Organisation2 (tpID, Sector) VALUES (1, 'nonprofit');
INSERT INTO Organisation2 (tpID, Sector) VALUES (2, 'public');
INSERT INTO Organisation2 (tpID, Sector) VALUES (3, 'private');
INSERT INTO Organisation2 (tpID, Sector) VALUES (4, 'public');
INSERT INTO Organisation2 (tpID, Sector) VALUES (5, 'private');


CREATE TABLE Project_Commences (
                                   pID INTEGER PRIMARY KEY,
                                   ManagerName VARCHAR(80),
                                   StartDate DATE,
                                   EstEndDate DATE,
                                   InitialInvestment FLOAT,
                                   country VARCHAR(30) NOT NULL,
                                   FOREIGN KEY (country) REFERENCES Government(country) ON DELETE CASCADE
);

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (101, 'Alice Green', '15-JAN-2023', '30-JUN-2024', 500000.0, 'Canada');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (102, 'Bob Carter', '01-MAY-2022', '01-DEC-2023', 750000.0, 'USA');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (103, 'Carlos Singh', '10-MAR-2024', '10-MAR-2025', 300000.0, 'Germany');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (104, 'Dana Lee', '01-JUL-2023', '15-JAN-2025', 900000.0, 'Canada');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (105, 'Eva Zhang', '20-OCT-2022', '20-MAY-2024', 650000.0, 'USA');


CREATE TABLE ProjectReport_Manages_Has (
                                           prID INTEGER PRIMARY KEY,
                                           ReportDate DATE,
                                           RemainingFunding FLOAT,
                                           Investment FLOAT,
                                           country VARCHAR(30) NOT NULL,
                                           CompletionStatus VARCHAR(50),
                                           pID INTEGER NOT NULL,
                                           FOREIGN KEY (pID) REFERENCES Project_Commences(pID) ON DELETE CASCADE,
                                           FOREIGN KEY (country) REFERENCES Government(country) ON DELETE CASCADE
);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (1, '01-JUN-2024', 10000.0, 300000.0, 'Canada', 'On Time', 101);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (2, '15-NOV-2023', 0.0, 700000.0, 'USA', 'Delayed', 102);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (3, '05-MAR-2025', 20000.0, 250000.0, 'Germany', 'Shelved', 103);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (4, '20-DEC-2024', 5000.0, 850000.0, 'Canada', 'Completed', 104);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (5, '10-SEP-2023', 10000.0, 600000.0, 'USA', 'On Time', 105);


CREATE TABLE IncomeTax_Gets_Pay (
                                    itID INTEGER PRIMARY KEY,
                                    Amount FLOAT,
                                    country VARCHAR(30) NOT NULL,
                                    DatePaid DATE,
                                    tpID INTEGER NOT NULL,
                                    FOREIGN KEY (tpID) REFERENCES TaxPayer_Has_ResideIn_Governs3(tpID) ON DELETE CASCADE,
                                    FOREIGN KEY (country) REFERENCES Government(country) ON DELETE CASCADE
);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (201, 1800.00, 'Canada', '15-APR-2024', 1);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (202, 3200.00, 'USA', '22-MAR-2024', 2);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (203, 6800.00, 'USA', '18-FEB-2024', 3);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (204, 2100.00, 'Germany', '30-JUN-2024', 4);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (205, 7200.00, 'Canada', '10-MAY-2024', 5);
