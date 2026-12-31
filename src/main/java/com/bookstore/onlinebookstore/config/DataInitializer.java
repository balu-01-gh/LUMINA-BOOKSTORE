package com.bookstore.onlinebookstore.config;

import com.bookstore.onlinebookstore.entity.Author;
import com.bookstore.onlinebookstore.entity.Book;
import com.bookstore.onlinebookstore.entity.Category;
import com.bookstore.onlinebookstore.entity.User;
import com.bookstore.onlinebookstore.repository.AuthorRepository;
import com.bookstore.onlinebookstore.repository.BookRepository;
import com.bookstore.onlinebookstore.repository.CategoryRepository;
import com.bookstore.onlinebookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

        private final AuthorRepository authorRepository;
        private final CategoryRepository categoryRepository;
        private final BookRepository bookRepository;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        @org.springframework.beans.factory.annotation.Value("${app.bootstrap.admin-password:}")
        private String adminPassword;

        @Override
        public void run(String... args) {
                if (userRepository.count() == 0) {
                        if (!StringUtils.hasText(adminPassword) || adminPassword.length() < 12) {
                                throw new IllegalStateException(
                                                "Set BOOKSTORE_ADMIN_PASSWORD to at least 12 characters before starting with an empty database");
                        }
                        User admin = User.builder()
                                        .username("admin")
                                        .password(passwordEncoder.encode(adminPassword))
                                        .email("admin@lumina.com")
                                        .fullName("System Administrator")
                                        .role("ROLE_ADMIN")
                                        .build();
                        userRepository.save(admin);
                }

                if (bookRepository.count() > 0) {
                        return;
                }

                // Create Categories
                Category fiction = Category.builder().name("Fiction")
                                .description("Literature in the form of prose that describes imaginary events and people.")
                                .build();
                Category sciFi = Category.builder().name("Science Fiction")
                                .description("Fiction based on imagined future scientific or technological advances.")
                                .build();
                Category fantasy = Category.builder().name("Fantasy")
                                .description("A genre of speculative fiction involving magical elements.").build();
                Category mystery = Category.builder().name("Mystery")
                                .description("Fiction dealing with crimes, their detection, and motives.").build();
                Category tech = Category.builder().name("Technology")
                                .description("Books about computers, programming, and digital innovation.").build();
                Category history = Category.builder().name("History")
                                .description("Non-fiction works about past events and civilizations.").build();
                Category selfHelp = Category.builder().name("Self-Help")
                                .description("Books designed to help people solve personal problems.").build();
                Category business = Category.builder().name("Business")
                                .description("Books about economics, management, and entrepreneurship.").build();
                categoryRepository
                                .saveAll(List.of(fiction, sciFi, fantasy, mystery, tech, history, selfHelp, business));

                // Create Authors
                Author rowling = Author.builder().name("J.K. Rowling")
                                .biography("British author best known for the Harry Potter series.").build();
                Author orwell = Author.builder().name("George Orwell")
                                .biography("English novelist, essayist, journalist, and critic.").build();
                Author asimov = Author.builder().name("Isaac Asimov")
                                .biography("American writer and professor, known for science fiction.").build();
                Author martin = Author.builder().name("George R.R. Martin")
                                .biography("American novelist and short-story writer in the fantasy genre.").build();
                Author christie = Author.builder().name("Agatha Christie")
                                .biography("English writer known for her 66 detective novels.").build();
                Author cleanCode = Author.builder().name("Robert C. Martin")
                                .biography("American software engineer and author of Clean Code.").build();
                Author tolkien = Author.builder().name("J.R.R. Tolkien")
                                .biography("English writer and philologist, author of The Hobbit.").build();
                Author harari = Author.builder().name("Yuval Noah Harari")
                                .biography("Israeli public intellectual and historian.").build();
                Author clear = Author.builder().name("James Clear")
                                .biography("American author and speaker focused on habits.").build();
                authorRepository.saveAll(
                                List.of(rowling, orwell, asimov, martin, christie, cleanCode, tolkien, harari, clear));

                // Create Books
                Book b1 = Book.builder()
                                .title("Harry Potter and the Sorcerer's Stone")
                                .description("A young boy discovers he is a wizard...")
                                .price(new BigDecimal("29.99"))
                                .isbn("978-0590353403")
                                .stock(50)
                                .category(fantasy)
                                .author(rowling)
                                .imageUrl("https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b2 = Book.builder()
                                .title("1984")
                                .description("A dystopian social science fiction novel...")
                                .price(new BigDecimal("15.99"))
                                .isbn("978-0451524935")
                                .stock(30)
                                .category(fiction)
                                .author(orwell)
                                .imageUrl("https://images.unsplash.com/photo-1541963463532-d68292c34b19?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b3 = Book.builder()
                                .title("Foundation")
                                .description("The first novel in Asimov's Foundation series...")
                                .price(new BigDecimal("24.50"))
                                .isbn("978-0553293357")
                                .stock(20)
                                .category(sciFi)
                                .author(asimov)
                                .imageUrl("https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b4 = Book.builder()
                                .title("A Game of Thrones")
                                .description("The first novel in A Song of Ice and Fire...")
                                .price(new BigDecimal("35.00"))
                                .isbn("978-0553103540")
                                .stock(40)
                                .category(fantasy)
                                .author(martin)
                                .imageUrl("https://images.unsplash.com/photo-1589998059171-988d887df646?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b5 = Book.builder()
                                .title("And Then There Were None")
                                .description("The world's best-selling mystery novel...")
                                .price(new BigDecimal("12.99"))
                                .isbn("978-0062073488")
                                .stock(25)
                                .category(mystery)
                                .author(christie)
                                .imageUrl("https://images.unsplash.com/photo-1516979187457-637abb4f9353?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b6 = Book.builder()
                                .title("Clean Code")
                                .description("A Handbook of Agile Software Craftsmanship...")
                                .price(new BigDecimal("45.00"))
                                .isbn("978-0132350884")
                                .stock(15)
                                .category(tech)
                                .author(cleanCode)
                                .imageUrl("https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b7 = Book.builder()
                                .title("Animal Farm")
                                .description("A satiric anthropomorphic novella...")
                                .price(new BigDecimal("9.99"))
                                .isbn("978-8129116123")
                                .stock(60)
                                .category(fiction)
                                .author(orwell)
                                .imageUrl("https://images.unsplash.com/photo-1474932430478-367dbb6832c1?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b8 = Book.builder()
                                .title("The Hobbit")
                                .description("A fantasy novel and children's book by J.R.R. Tolkien.")
                                .price(new BigDecimal("19.99"))
                                .isbn("978-0547928226")
                                .stock(35)
                                .category(fantasy)
                                .author(tolkien)
                                .imageUrl("https://images.unsplash.com/photo-1621350233037-2d4d10f44372?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b9 = Book.builder()
                                .title("Sapiens")
                                .description("A Brief History of Humankind.")
                                .price(new BigDecimal("22.00"))
                                .isbn("978-0062316097")
                                .stock(25)
                                .category(history)
                                .author(harari)
                                .imageUrl("https://images.unsplash.com/photo-1589829085413-56de8ae18c73?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b10 = Book.builder()
                                .title("Atomic Habits")
                                .description("An Easy & Proven Way to Build Good Habits & Break Bad Ones.")
                                .price(new BigDecimal("18.50"))
                                .isbn("978-0735211292")
                                .stock(100)
                                .category(selfHelp)
                                .author(clear)
                                .imageUrl("https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b11 = Book.builder()
                                .title("Harry Potter and the Chamber of Secrets")
                                .description("The second book in the Harry Potter series.")
                                .price(new BigDecimal("29.99"))
                                .isbn("978-0439064874")
                                .stock(45)
                                .category(fantasy)
                                .author(rowling)
                                .imageUrl("https://images.unsplash.com/photo-1626618012641-bfbca5a31239?auto=format&fit=crop&w=800&q=80")
                                .build();

                Book b12 = Book.builder()
                                .title("The Murder of Roger Ackroyd")
                                .description("A masterpiece of detective fiction.")
                                .price(new BigDecimal("11.50"))
                                .isbn("978-0007119271")
                                .stock(15)
                                .category(mystery)
                                .author(christie)
                                .imageUrl("https://images.unsplash.com/photo-1587876202277-ac3427636a2a?auto=format&fit=crop&w=800&q=80")
                                .build();

                bookRepository.saveAll(List.of(b1, b2, b3, b4, b5, b6, b7, b8, b9, b10, b11, b12));
        }
}
