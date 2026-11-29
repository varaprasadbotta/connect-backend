package com.connect;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.DriverManager;
import java.util.ArrayList;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

class HashtagMigrationTests {

    @Test
    void indexesHashtagsInPostsCreatedBeforeTheHashtagModule() throws Exception {
        String url = "jdbc:h2:mem:connect-upgrade;MODE=MySQL;DB_CLOSE_DELAY=-1";
        Flyway.configure().dataSource(url, "sa", "").target("5").load().migrate();

        try (var connection = DriverManager.getConnection(url, "sa", "");
                var insert = connection.createStatement()) {
            insert.executeUpdate("""
                    insert into users (id, username, email, password_hash, display_name, created_at)
                    values (1, 'existing_user', 'existing@example.com', 'unused', 'Existing user', current_timestamp)
                    """);
            insert.executeUpdate("""
                    insert into posts (id, author_id, content, created_at)
                    values (1, 1, 'An earlier post with #Connect and #CONNECT #Java', current_timestamp)
                    """);
        }

        Flyway.configure().dataSource(url, "sa", "").load().migrate();
        try (var connection = DriverManager.getConnection(url, "sa", "");
                var select = connection.createStatement();
                var rows = select.executeQuery("select tag from post_hashtags where post_id = 1 order by tag")) {
            var tags = new ArrayList<String>();
            while (rows.next()) {
                tags.add(rows.getString("tag"));
            }
            assertThat(tags).containsExactly("connect", "java");
        }
    }
}
