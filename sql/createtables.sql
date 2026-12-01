USE payment_scheduler;

CREATE TABLE customer (
                          id          INT NOT NULL AUTO_INCREMENT,
                          first_name  VARCHAR(45) NOT NULL,
                          last_name   VARCHAR(45) NOT NULL,
                          email       VARCHAR(100) NOT NULL,
                          active      BOOLEAN NOT NULL DEFAULT TRUE,
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_customer_email (email)
);

CREATE TABLE scheduled_payment (
                                   id              INT NOT NULL AUTO_INCREMENT,
                                   customer_id     INT NOT NULL,
                                   amount          DECIMAL(10,2) NOT NULL,
                                   late_fee        DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                                   card_last4      CHAR(4) NOT NULL,
                                   channel         VARCHAR(20) NOT NULL,
                                   created_by      VARCHAR(10) NOT NULL,
                                   frequency       VARCHAR(20) NOT NULL,
                                   due_date        DATE NOT NULL,
                                   scheduled_date  DATE NOT NULL,
                                   next_run_date   DATE,
                                   status          VARCHAR(20) NOT NULL,
                                   PRIMARY KEY (id),
                                   CONSTRAINT fk_payment_customer
                                       FOREIGN KEY (customer_id) REFERENCES customer (id)
);