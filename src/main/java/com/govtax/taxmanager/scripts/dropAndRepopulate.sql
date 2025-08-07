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
VALUES (3, 72000.00, 'David Lee', 0, '3', 18.5, 'Canada');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (4, 31000.00, 'Maria Garcia', 1, '2', 10.0, 'Canada');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (5, 63000.00, 'John Patel', 0, '1', 14.2, 'Canada');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (6, 47000.00, 'Emily Wong', 1, '3', 11.8, 'Canada');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (7, 150000.00, 'MapleLeaf Data Systems', 1, '1', 25.0, 'Canada');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (8, 235000.00, 'NorthernByte Analytics', 0, '2', 30.0, 'Canada');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (11, 76000.00, 'Carlos Reyes', 1, '3', 18.3, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (12, 52000.00, 'Laura Thompson', 0, '1', 13.7, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (13, 68000.00, 'Michael Nguyen', 1, '2', 16.5, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (14, 59000.00, 'Daniel Kim', 1, '1', 14.9, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (15, 43000.00, 'Samantha Green', 0, '3', 11.2, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (16, 47000.00, 'Andy White', 0, '2', 12.1, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (17, 180000.00, 'Starforge Solutions', 1, '3', 27.5, 'USA');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (18, 210000.00, 'BlueCanyon Dynamics', 0, '2', 31.0, 'USA');


INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (21, 102000.00, 'Eva Zhang', 1, '3', 22.5, 'Germany');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (22, 88000.00, 'Lukas Meier', 0, '2', 17.4, 'Germany');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (23, 95000.00, 'Sophie', 1, '1', 19.6, 'Germany');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (24, 67000.00, 'Jonas Schneider', 0, '3', 14.2, 'Germany');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (25, 73000.00, 'Anna Fischer', 1, '2', 15.8, 'Germany');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (26, 56000.00, 'Tim Weber', 0, '1', 12.9, 'Germany');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (27, 195000.00, 'Technovista AG', 1, '1', 28.3, 'Germany');

INSERT INTO TaxPayer_Has_ResideIn_Governs3 (tpID, Income, Name, TaxFiledStatus, tier, IncomePercent, country)
VALUES (28, 240000.00, 'KraftWerk Innovations', 0, '3', 32.0, 'Germany');


CREATE TABLE Assets_Have (
                             tpID INTEGER NOT NULL,
                             assetID INTEGER,
                             Utilized INTEGER,
                             Cost FLOAT,
                             PRIMARY KEY (tpID, assetID),
                             FOREIGN KEY (tpID) REFERENCES TaxPayer_Has_ResideIn_Governs3(tpID) ON DELETE CASCADE
);

INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (1, 101, 1, 15000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (2, 102, 0, 8000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (3, 103, 1, 22000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (3, 104, 1, 15000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (4, 105, 0, 5000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (5, 106, 1, 12000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (6, 107, 0, 9500.0);

INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (11, 201, 1, 18000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (12, 202, 1, 13000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (14, 205, 1, 14500.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (15, 206, 0, 11000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (16, 207, 1, 9500.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (16, 208, 1, 3000.0);

INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (21, 301, 1, 25000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (22, 302, 0, 18000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (23, 303, 1, 19500.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (24, 304, 1, 14000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (24, 305, 1, 6000.0);
INSERT INTO Assets_Have (tpID, assetID, Utilized, Cost) VALUES (25, 306, 0, 12500.0);

CREATE TABLE Individual1 (
                             DateOfBirth DATE  PRIMARY KEY,
                             isTaxable INTEGER
);

INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES (TO_DATE('15-JAN-2015', 'DD-MON-YYYY'), 1);
INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES (TO_DATE('22-MAR-1980', 'DD-MON-YYYY'), 1);
INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES (TO_DATE('25-JUL-2007', 'DD-MON-YYYY'), 0);
INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES (TO_DATE('10-DEC-2015', 'DD-MON-YYYY'), 0);
INSERT INTO Individual1 (DateOfBirth, isTaxable) VALUES (TO_DATE('05-JAN-2006', 'DD-MON-YYYY'), 1);


CREATE TABLE Individual2 (
                             tpID INTEGER PRIMARY KEY,
                             DateOfBirth DATE,
                             Profession VARCHAR(80),
                             FOREIGN KEY (tpID) REFERENCES TaxPayer_Has_ResideIn_Governs3(tpID) ON DELETE CASCADE
);


INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (1, TO_DATE('15-JUN-2000', 'DD-MON-YYYY'), 'Software Engineer');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (2, TO_DATE('23-NOV-1985', 'DD-MON-YYYY'), 'Teacher');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (3, TO_DATE('02-AUG-1990', 'DD-MON-YYYY'), 'Accountant');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (4, TO_DATE('10-JAN-1999', 'DD-MON-YYYY'), 'Nurse');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (5, TO_DATE('30-MAR-2003', 'DD-MON-YYYY'), 'Freelancer');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (6, TO_DATE('08-MAY-1995', 'DD-MON-YYYY'), 'Graphic Designer');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (11, TO_DATE('18-DEC-1987', 'DD-MON-YYYY'), 'Data Analyst');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (12, TO_DATE('25-JUL-1992', 'DD-MON-YYYY'), 'Financial Advisor');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (13, TO_DATE('14-APR-1989', 'DD-MON-YYYY'), 'Marketing Manager');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (14, TO_DATE('05-SEP-1993', 'DD-MON-YYYY'), 'Consultant');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (15, TO_DATE('22-JUN-2001', 'DD-MON-YYYY'), 'Web Developer');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (16, TO_DATE('11-FEB-1990', 'DD-MON-YYYY'), 'Project Manager');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (21, TO_DATE('04-OCT-1984', 'DD-MON-YYYY'), 'Engineer');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (22, TO_DATE('12-MAR-1988', 'DD-MON-YYYY'), 'IT Specialist');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (23, TO_DATE('09-JUL-1991', 'DD-MON-YYYY'), 'HR Manager');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (24, TO_DATE('03-JAN-1994', 'DD-MON-YYYY'), 'Architect');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (25, TO_DATE('27-MAY-1996', 'DD-MON-YYYY'), 'Economist');
INSERT INTO Individual2 (tpID, DateOfBirth, Profession) VALUES (26, TO_DATE('16-AUG-1998', 'DD-MON-YYYY'), 'UX Designer');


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

INSERT INTO Organisation2 (tpID, Sector) VALUES (7, 'private');
INSERT INTO Organisation2 (tpID, Sector) VALUES (8, 'public');

INSERT INTO Organisation2 (tpID, Sector) VALUES (17, 'private');
INSERT INTO Organisation2 (tpID, Sector) VALUES (18, 'nonprofit');

INSERT INTO Organisation2 (tpID, Sector) VALUES (27, 'public');
INSERT INTO Organisation2 (tpID, Sector) VALUES (28, 'private');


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
VALUES (101, 'Alice Green', TO_DATE('15-JAN-2023', 'DD-MON-YYYY'), TO_DATE('30-JUN-2024', 'DD-MON-YYYY'), 500000.0, 'Canada');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (102, 'Noah Turner', TO_DATE('01-MAR-2024', 'DD-MON-YYYY'), TO_DATE('15-DEC-2025', 'DD-MON-YYYY'), 120000000.0, 'Canada');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (103, 'Noah Turner', TO_DATE('10-MAY-2022', 'DD-MON-YYYY'), TO_DATE('30-NOV-2024', 'DD-MON-YYYY'), 90000000.0, 'Canada');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (201, 'James Carter', TO_DATE('01-FEB-2023', 'DD-MON-YYYY'), TO_DATE('01-AUG-2025', 'DD-MON-YYYY'), 750000000.0, 'USA');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (202, 'Olivia Brooks', TO_DATE('20-JUL-2024', 'DD-MON-YYYY'), TO_DATE('30-SEP-2026', 'DD-MON-YYYY'), 560000000.0, 'USA');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (203, 'William Evans', TO_DATE('01-JAN-2022', 'DD-MON-YYYY'), TO_DATE('01-JAN-2025', 'DD-MON-YYYY'), 680000000.0, 'USA');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (301, 'Anna Hoffmann', TO_DATE('10-APR-2023', 'DD-MON-YYYY'), TO_DATE('10-OCT-2024', 'DD-MON-YYYY'), 320000000.0, 'Germany');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (302, 'Tim Becker', TO_DATE('15-JUN-2022', 'DD-MON-YYYY'), TO_DATE('15-DEC-2024', 'DD-MON-YYYY'), 450000000.0, 'Germany');

INSERT INTO Project_Commences (pID, ManagerName, StartDate, EstEndDate, InitialInvestment, country)
VALUES (303, 'Anna Hoffmann', TO_DATE('01-SEP-2024', 'DD-MON-YYYY'), TO_DATE('01-MAR-2026', 'DD-MON-YYYY'), 380000000.0, 'Germany');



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
VALUES (1, TO_DATE('01-MAY-2024', 'DD-MON-YYYY'), 25000.0, 0.0, 'Canada', 'Completed', 101);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (2, TO_DATE('10-MAR-2025', 'DD-MON-YYYY'), 0.0, 0.0, 'Canada', 'Completed', 102);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (3, TO_DATE('05-SEP-2024', 'DD-MON-YYYY'), 2000000.0, 870000.0, 'Canada', 'Delayed', 103);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (4, TO_DATE('15-JUL-2025', 'DD-MON-YYYY'), 50000.0, 740000.0, 'USA', 'Completed', 201);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (5, TO_DATE('30-JUL-2025', 'DD-MON-YYYY'), 100.0, 0.0, 'USA', 'On Time', 202);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (6, TO_DATE('01-DEC-2024', 'DD-MON-YYYY'), 0.0, 0.0, 'USA', 'Shelved', 203);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (7, TO_DATE('20-AUG-2024', 'DD-MON-YYYY'), 0.0, 0.0, 'Germany', 'Completed', 301);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (8, TO_DATE('10-SEP-2024', 'DD-MON-YYYY'), 40000.0, 440000.0, 'Germany', 'Delayed', 302);

INSERT INTO ProjectReport_Manages_Has (prID, ReportDate, RemainingFunding, Investment, country, CompletionStatus, pID)
VALUES (9, TO_DATE('15-JUL-2025', 'DD-MON-YYYY'), 0.0, 0.0, 'Germany', 'Completed', 303);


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
VALUES (201, 1800.00, 'Canada', TO_DATE('15-APR-2024', 'DD-MON-YYYY'), 1);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (202, 3200.00, 'USA', TO_DATE('22-MAR-2024', 'DD-MON-YYYY'), 2);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (203, 6800.00, 'USA', TO_DATE('18-FEB-2024', 'DD-MON-YYYY'), 3);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (204, 2100.00, 'Germany', TO_DATE('30-JUN-2024', 'DD-MON-YYYY'), 4);

INSERT INTO IncomeTax_Gets_Pay (itID, Amount, country, DatePaid, tpID)
VALUES (205, 7200.00, 'Canada', TO_DATE('10-MAY-2024', 'DD-MON-YYYY'), 5);
