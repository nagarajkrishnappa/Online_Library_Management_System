-- ============================================
-- Online Library Management System Database
-- ============================================

-- Create Database (if not exists)
CREATE DATABASE IF NOT EXISTS online_library_db;
USE online_library_db;

-- ============================================
-- TABLE: USERS (Stores user information)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    address VARCHAR(255),
    user_role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================
-- TABLE: CATEGORIES (Book categories)
-- ============================================
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- TABLE: BOOKS (Stores book information)
-- ============================================
CREATE TABLE IF NOT EXISTS books (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    category_id BIGINT,
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    publication_year INT,
    publisher VARCHAR(100),
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- ============================================
-- TABLE: BORROWINGS (Tracks book borrowing)
-- ============================================
CREATE TABLE IF NOT EXISTS borrowings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    borrow_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date DATE NOT NULL,
    return_date DATE,
    status ENUM('BORROWED', 'RETURNED', 'OVERDUE') DEFAULT 'BORROWED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

-- ============================================
-- Create Indexes for better performance
-- ============================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_books_isbn ON books(isbn);
CREATE INDEX idx_books_category ON books(category_id);
CREATE INDEX idx_borrowings_user ON borrowings(user_id);
CREATE INDEX idx_borrowings_book ON borrowings(book_id);
CREATE INDEX idx_borrowings_status ON borrowings(status);

-- ============================================
-- Sample Data (Optional - for testing)
-- ============================================

-- Insert sample user
INSERT INTO users (email, password, full_name, user_role) VALUES
('admin@library.com', 'admin123', 'Admin User', 'ADMIN'),
('user@library.com', 'user123', 'John Doe', 'USER');

-- Insert sample categories
INSERT INTO categories (category_name, description) VALUES
('Fiction', 'Fictional novels and stories'),
('Non-Fiction', 'Educational and informational books'),
('Science', 'Science and technology books'),
('History', 'Historical books and references'),
('Technology', 'Programming and tech books');

-- Insert sample books
INSERT INTO books (title, author, isbn, category_id, total_copies, available_copies, publication_year, publisher) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', '978-0743273565', 1, 5, 3, 1925, 'Scribner'),
('To Kill a Mockingbird', 'Harper Lee', '978-0061120084', 1, 4, 2, 1960, 'J. B. Lippincott'),
('A Brief History of Time', 'Stephen Hawking', '978-0553380163', 3, 3, 1, 1988, 'Bantam'),
('The Art of Computer Programming', 'Donald Knuth', '978-0201896831', 5, 2, 1, 1968, 'Addison-Wesley'),
('Sapiens', 'Yuval Noah Harari', '978-0062316097', 2, 6, 4, 2011, 'Harper');
