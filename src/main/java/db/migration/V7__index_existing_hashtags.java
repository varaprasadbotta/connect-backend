package db.migration;

import java.sql.Connection;
import java.sql.SQLException;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import com.connect.hashtag.service.Hashtags;

public class V7__index_existing_hashtags extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws SQLException {
        Connection connection = context.getConnection();
        try (var select = connection.prepareStatement(
                "select id, content from posts where id > ? order by id limit 500");
                var insert = connection.prepareStatement(
                        "insert into post_hashtags (post_id, tag) values (?, ?)")) {
            long lastId = 0;
            while (true) {
                select.setLong(1, lastId);
                int records = 0;
                try (var posts = select.executeQuery()) {
                    while (posts.next()) {
                        lastId = posts.getLong("id");
                        for (String tag : Hashtags.extract(posts.getString("content"))) {
                            insert.setLong(1, lastId);
                            insert.setString(2, tag);
                            insert.addBatch();
                        }
                        records++;
                    }
                }
                insert.executeBatch();
                if (records < 500) {
                    return;
                }
            }
        }
    }
}
