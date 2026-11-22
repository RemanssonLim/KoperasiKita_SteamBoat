-- 1. Data Univ Students - BAAK
CREATE TABLE students (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    nim VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NULL,
    major VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_students_nim (nim)
) ENGINE=InnoDB;

-- 2. Type of Roles
CREATE TABLE roles (
    id INT UNSIGNED AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_roles_name (name)
) ENGINE=InnoDB;

-- 3. Type of Permission
CREATE TABLE permissions (
    id INT UNSIGNED AUTO_INCREMENT,
    code VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_permissions_code (code)
) ENGINE=InnoDB;

-- 4. Master Role permission
CREATE TABLE role_permissions (
    role_id INT UNSIGNED NOT NULL,
    permission_id INT UNSIGNED NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id)
        REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id)
        REFERENCES permissions(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. User accounts, cooperative membership, and main app balance
CREATE TABLE users (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    nim VARCHAR(30) NULL,
    role_id INT UNSIGNED NOT NULL,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    registration_fee DECIMAL(12,2) NOT NULL DEFAULT 50000.00,
    balance DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    registration_paid BOOLEAN NOT NULL DEFAULT FALSE,
    registration_paid_at TIMESTAMP NULL,
    joined_at DATE NULL,
    status ENUM(
        'pending',
        'active',
        'rejected',
        'inactive'
    ) NOT NULL DEFAULT 'pending',
    approved_by BIGINT UNSIGNED NULL,
    approved_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_nim (nim),
    UNIQUE KEY uq_users_email (email),
    FOREIGN KEY (nim)
        REFERENCES students(nim) ON DELETE RESTRICT,
    FOREIGN KEY (role_id)
        REFERENCES roles(id) ON DELETE RESTRICT,
    FOREIGN KEY (approved_by)
        REFERENCES users(id) ON DELETE SET NULL,
    CHECK (registration_fee >= 0),
    CHECK (balance >= 0)
) ENGINE=InnoDB;

-- 6. Main app balance transaction history (top-up, marketplace payment, etc.)
CREATE TABLE wallet_transactions (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    type ENUM('topup', 'marketplace_payment', 'marketplace_sale', 'refund', 'adjustment') NOT NULL,
    amount DECIMAL(14,2) NOT NULL,
    balance_before DECIMAL(14,2) NOT NULL,
    balance_after DECIMAL(14,2) NOT NULL,
    reference_type VARCHAR(50) NULL,
    reference_id BIGINT UNSIGNED NULL,
    description VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE RESTRICT,
    CHECK (amount > 0),
    CHECK (balance_before >= 0),
    CHECK (balance_after >= 0)
) ENGINE=InnoDB;

-- 7. Campus activity approvals / campus integration
CREATE TABLE campus_approvals (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    campus_name VARCHAR(150) NOT NULL,
    event_name VARCHAR(150) NOT NULL,
    notes TEXT NULL,
    status ENUM(
        'pending',
        'verified',
        'rejected'
    ) NOT NULL DEFAULT 'pending',
    submitted_by BIGINT UNSIGNED NULL,
    verified_by BIGINT UNSIGNED NULL,
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (submitted_by)
        REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (verified_by)
        REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 8. Campus events (booth & tenant revenue source)
CREATE TABLE events (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    location VARCHAR(255) NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    registration_deadline DATETIME NULL,
    status ENUM(
        'open',
        'closed',
        'completed',
        'cancelled'
    ) NOT NULL DEFAULT 'open',
    created_by BIGINT UNSIGNED NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (created_by)
        REFERENCES users(id) ON DELETE RESTRICT,
    CHECK (end_date >= start_date)
) ENGINE=InnoDB;

-- 9. Event registrations
CREATE TABLE event_registrations (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    event_id BIGINT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NOT NULL,
    stand_name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    contact_phone VARCHAR(20) NULL,
    status ENUM(
        'pending',
        'verifying',
        'approved',
        'rejected',
        'cancelled'
    ) NOT NULL DEFAULT 'pending',
    notes TEXT NULL,
    verified_by BIGINT UNSIGNED NULL,
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_event_student (event_id, student_id),
    FOREIGN KEY (event_id)
        REFERENCES events(id) ON DELETE RESTRICT,
    FOREIGN KEY (student_id)
        REFERENCES students(id) ON DELETE RESTRICT,
    FOREIGN KEY (verified_by)
        REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 10. Marketplace products & services (categories cleaned up)
CREATE TABLE products (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    seller_nim VARCHAR(30) NOT NULL,
    event_registration_id BIGINT UNSIGNED NULL,
    category ENUM(
        'merchandise',
        'student_service',
        'bazaar_umkm',
        'student_stall',
        'seminar',
        'expo',
        'festival',
        'ormawa_ukm'
    ) NOT NULL DEFAULT 'student_stall',
    name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    price DECIMAL(12,2) NOT NULL,
    stock INT UNSIGNED NOT NULL DEFAULT 0,
    image_upload VARCHAR(255) NULL,
    status ENUM(
        'active',
        'inactive'
    ) NOT NULL DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (seller_nim)
        REFERENCES users(nim) ON DELETE RESTRICT,
    FOREIGN KEY (event_registration_id)
        REFERENCES event_registrations(id) ON DELETE SET NULL,
    CHECK (price >= 0)
) ENGINE=InnoDB;

-- 11. Marketplace orders (paid exclusively via app balance)
CREATE TABLE orders (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    order_number VARCHAR(50) NOT NULL,
    buyer_id BIGINT UNSIGNED NOT NULL,
    seller_nim VARCHAR(30) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
    pickup_location VARCHAR(255) NULL,
    buyer_notes TEXT NULL,
    status ENUM(
        'unpaid',
        'paid',
        'completed',
        'cancelled'
    ) NOT NULL DEFAULT 'unpaid',
    paid_at TIMESTAMP NULL,
    verified_by BIGINT UNSIGNED NULL,
    verified_at TIMESTAMP NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_orders_order_number (order_number),
    FOREIGN KEY (buyer_id)
        REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (seller_nim)
        REFERENCES users(nim) ON DELETE RESTRICT,
    FOREIGN KEY (verified_by)
        REFERENCES users(id) ON DELETE SET NULL,
    CHECK (total_amount >= 0)
) ENGINE=InnoDB;

-- 12. Product / service items in an order
CREATE TABLE order_items (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    order_id BIGINT UNSIGNED NOT NULL,
    product_id BIGINT UNSIGNED NOT NULL,
    product_name VARCHAR(150) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    qty INT UNSIGNED NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id)
        REFERENCES products(id) ON DELETE RESTRICT,
    CHECK (qty > 0),
    CHECK (price >= 0),
    CHECK (subtotal >= 0)
) ENGINE=InnoDB;

-- 13. Student organization / committee cash & financial transactions
CREATE TABLE ukm_transactions (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    ukm_name VARCHAR(100) NOT NULL,
    type ENUM('income', 'expense') NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    notes TEXT NOT NULL,
    upload_file VARCHAR(255) NULL,
    created_by BIGINT UNSIGNED NOT NULL,
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (created_by)
        REFERENCES users(id) ON DELETE RESTRICT,
    CHECK (amount > 0)
) ENGINE=InnoDB;

/* NOT FIX
-- 14. Member loans (limit based on membership duration + installments)
CREATE TABLE loans (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    fee DECIMAL(10,2) NOT NULL DEFAULT 5000.00,
    installment_count INT UNSIGNED NOT NULL DEFAULT 1,
    reason TEXT NOT NULL,
    due_date DATE NOT NULL,
    status ENUM(
        'pending',
        'approved',
        'rejected',
        'active',
        'paid'
    ) NOT NULL DEFAULT 'pending',
    verified_by BIGINT UNSIGNED NULL,
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (verified_by)
        REFERENCES users(id) ON DELETE SET NULL,
    CHECK (amount > 0),
    CHECK (fee >= 0),
    CHECK (installment_count >= 1)
) ENGINE=InnoDB;

-- 15. Loan installment schedules and payments
CREATE TABLE loan_installments (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    loan_id BIGINT UNSIGNED NOT NULL,
    installment_no INT UNSIGNED NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    due_date DATE NOT NULL,
    payment_method ENUM('bank_transfer', 'qris', 'cash') NULL,
    upload_file VARCHAR(255) NULL,
    status ENUM(
        'unpaid',
        'verifying',
        'paid',
        'late'
    ) NOT NULL DEFAULT 'unpaid',
    paid_at TIMESTAMP NULL,
    verified_by BIGINT UNSIGNED NULL,
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_loan_installment_no (loan_id, installment_no),
    FOREIGN KEY (loan_id)
        REFERENCES loans(id) ON DELETE CASCADE,
    FOREIGN KEY (verified_by)
        REFERENCES users(id) ON DELETE SET NULL,
    CHECK (amount > 0)
) ENGINE=InnoDB;
*/

-- 16. System activity logs
CREATE TABLE activity_logs (
    id BIGINT UNSIGNED AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NULL,
    action VARCHAR(100) NOT NULL,
    notes TEXT NOT NULL,
    ip VARCHAR(45) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;