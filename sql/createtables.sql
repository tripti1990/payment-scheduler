CREATE DATABASE IF NOT EXISTS payment_scheduler;
USE payment_scheduler;

CREATE TABLE customer (
                          id          INT NOT NULL AUTO_INCREMENT,
                          first_name  VARCHAR(45) NOT NULL,
                          last_name   VARCHAR(45) NOT NULL,
                          email       VARCHAR(100) NOT NULL,
                          phone       VARCHAR(20),
                          active      BOOLEAN NOT NULL DEFAULT TRUE,
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_customer_email (email)
);

CREATE TABLE scheduled_payment (
                                   id               INT NOT NULL AUTO_INCREMENT,
                                   customer_id      INT NOT NULL,
                                   amount           DECIMAL(10,2) NOT NULL,
                                   late_fee         DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                                   card_last4       CHAR(4) NOT NULL,
                                   channel          VARCHAR(20) NOT NULL,
                                   created_by       VARCHAR(10) NOT NULL,
                                   frequency        VARCHAR(20) NOT NULL,
                                   due_date         DATE NOT NULL,
                                   scheduled_date   DATE NOT NULL,
                                   next_run_date    DATE,
                                   status           VARCHAR(20) NOT NULL,
                                   failed_attempts  INT NOT NULL DEFAULT 0,
                                   PRIMARY KEY (id),
                                   CONSTRAINT fk_payment_customer
                                       FOREIGN KEY (customer_id) REFERENCES customer (id)
);

CREATE TABLE batch_run (
                           id             INT NOT NULL AUTO_INCREMENT,
                           run_date       DATE NOT NULL,
                           started_at     DATETIME NOT NULL,
                           finished_at    DATETIME,
                           total_count    INT NOT NULL DEFAULT 0,
                           success_count  INT NOT NULL DEFAULT 0,
                           failed_count   INT NOT NULL DEFAULT 0,
                           PRIMARY KEY (id)
);

CREATE TABLE payment_attempt (
                                 id              INT NOT NULL AUTO_INCREMENT,
                                 payment_id      INT NOT NULL,
                                 batch_run_id    INT NOT NULL,
                                 attempt_number  INT NOT NULL,
                                 status          VARCHAR(10) NOT NULL,
                                 failure_reason  VARCHAR(100),
                                 attempted_at    DATETIME NOT NULL,
                                 PRIMARY KEY (id),
                                 CONSTRAINT fk_attempt_payment
                                     FOREIGN KEY (payment_id) REFERENCES scheduled_payment (id),
                                 CONSTRAINT fk_attempt_batch
                                     FOREIGN KEY (batch_run_id) REFERENCES batch_run (id)
);