package com.oes.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private MongoClient mongoClient;
    private MongoDatabase database;

    private DatabaseConnection() {
        // Connect to MongoDB — supports Atlas via environment variable
        try {
            String uri = System.getenv("MONGODB_URI");
            if (uri == null || uri.isEmpty()) {
                uri = System.getProperty("mongodb.uri", "mongodb://localhost:27017");
            }
            mongoClient = MongoClients.create(uri);
            database = mongoClient.getDatabase("oes_db");
            System.out.println("Connected to MongoDB successfully.");
        } catch (Exception e) {
            System.err.println("Failed to connect to MongoDB: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public MongoDatabase getDatabase() {
        return database;
    }
}
