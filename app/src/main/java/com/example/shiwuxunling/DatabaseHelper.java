package com.example.shiwuxunling;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "lostfound.db";
    private static final int DATABASE_VERSION = 3;
    
    private static final String TABLE_ITEMS = "items";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_DESCRIPTION = "description";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_LOCATION = "location";
    private static final String COLUMN_CONTACT_INFO = "contact_info";
    private static final String COLUMN_IMAGE_URI = "image_uri";
    private static final String COLUMN_TIMESTAMP = "timestamp";
    private static final String COLUMN_TYPE = "type";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_STATUS = "status"; // 0=活跃, 1=已解决
    
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_USERNAME = "username";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_NICKNAME = "nickname";
    private static final String COLUMN_USER_CONTACT = "contact_info";
    private static final String COLUMN_USER_CREATE_TIME = "create_time";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_USERNAME + " TEXT UNIQUE NOT NULL,"
                + COLUMN_USER_PASSWORD + " TEXT NOT NULL,"
                + COLUMN_USER_NICKNAME + " TEXT NOT NULL,"
                + COLUMN_USER_CONTACT + " TEXT NOT NULL,"
                + COLUMN_USER_CREATE_TIME + " INTEGER"
                + ")";
        db.execSQL(createUsersTable);
        
        String createItemsTable = "CREATE TABLE " + TABLE_ITEMS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITLE + " TEXT NOT NULL,"
                + COLUMN_DESCRIPTION + " TEXT,"
                + COLUMN_CATEGORY + " TEXT,"
                + COLUMN_LOCATION + " TEXT,"
                + COLUMN_CONTACT_INFO + " TEXT,"
                + COLUMN_IMAGE_URI + " TEXT,"
                + COLUMN_TIMESTAMP + " INTEGER,"
                + COLUMN_TYPE + " INTEGER,"
                + COLUMN_USER_ID + " INTEGER,"
                + COLUMN_STATUS + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ")"
                + ")";
        db.execSQL(createItemsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_ITEMS + " RENAME TO " + TABLE_ITEMS + "_backup");
            
            onCreate(db);
            
            db.execSQL("INSERT INTO " + TABLE_ITEMS + " SELECT *, -1, 0 FROM " + TABLE_ITEMS + "_backup");
            
            db.execSQL("DROP TABLE " + TABLE_ITEMS + "_backup");
        } else if (oldVersion < 3) {
            // 添加状态字段
            db.execSQL("ALTER TABLE " + TABLE_ITEMS + " ADD COLUMN " + COLUMN_STATUS + " INTEGER DEFAULT 0");
        }
    }

    public long registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_USER_USERNAME, user.getUsername());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_NICKNAME, user.getNickname());
        values.put(COLUMN_USER_CONTACT, user.getContactInfo());
        values.put(COLUMN_USER_CREATE_TIME, user.getCreateTime());
        
        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }
    
    public User loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, 
                               COLUMN_USER_USERNAME + "=? AND " + COLUMN_USER_PASSWORD + "=?", 
                               new String[]{username, password}, null, null, null);
        
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_USERNAME)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)));
            user.setNickname(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NICKNAME)));
            user.setContactInfo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_CONTACT)));
            user.setCreateTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_CREATE_TIME)));
        }
        
        cursor.close();
        db.close();
        return user;
    }
    
    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ID}, 
                               COLUMN_USER_USERNAME + "=?", new String[]{username}, 
                               null, null, null);
        
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }
    
    public User getUserById(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COLUMN_ID + "=?", 
                               new String[]{String.valueOf(userId)}, null, null, null);
        
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_USERNAME)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)));
            user.setNickname(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NICKNAME)));
            user.setContactInfo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_CONTACT)));
            user.setCreateTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_CREATE_TIME)));
        }
        
        cursor.close();
        db.close();
        return user;
    }

    public long insertItem(Item item, long userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_TITLE, item.getTitle());
        values.put(COLUMN_DESCRIPTION, item.getDescription());
        values.put(COLUMN_CATEGORY, item.getCategory());
        values.put(COLUMN_LOCATION, item.getLocation());
        values.put(COLUMN_CONTACT_INFO, item.getContactInfo());
        values.put(COLUMN_IMAGE_URI, item.getImageUri());
        values.put(COLUMN_TIMESTAMP, item.getTimestamp());
        values.put(COLUMN_TYPE, item.getType());
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_STATUS, item.getStatus());
        
        long id = db.insert(TABLE_ITEMS, null, values);
        db.close();
        return id;
    }

    public List<Item> getAllItems() {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + 
                           " WHERE " + COLUMN_STATUS + " = 0" +
                           " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                Item item = createItemFromCursor(cursor);
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return itemList;
    }

    public List<Item> searchItems(String keyword) {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + 
                           " WHERE (" + COLUMN_TITLE + " LIKE ? OR " + 
                           COLUMN_DESCRIPTION + " LIKE ? OR " +
                           COLUMN_CATEGORY + " LIKE ?) AND " +
                           COLUMN_STATUS + " = 0" +
                           " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        String searchPattern = "%" + keyword + "%";
        Cursor cursor = db.rawQuery(selectQuery, new String[]{searchPattern, searchPattern, searchPattern});
        
        if (cursor.moveToFirst()) {
            do {
                Item item = createItemFromCursor(cursor);
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return itemList;
    }

    public Item getItem(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ITEMS, null, COLUMN_ID + "=?", 
                               new String[]{String.valueOf(id)}, null, null, null);
        
        Item item = null;
        if (cursor.moveToFirst()) {
            item = createItemFromCursor(cursor);
        }
        
        cursor.close();
        db.close();
        return item;
    }

    public List<Item> getItemsByType(int type) {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + 
                           " WHERE " + COLUMN_TYPE + " = ? AND " + COLUMN_STATUS + " = 0" +
                           " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(type)});
        
        if (cursor.moveToFirst()) {
            do {
                Item item = createItemFromCursor(cursor);
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return itemList;
    }

    public List<Item> searchItemsByType(String keyword, int type) {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + 
                           " WHERE (" + COLUMN_TITLE + " LIKE ? OR " + 
                           COLUMN_DESCRIPTION + " LIKE ? OR " +
                           COLUMN_CATEGORY + " LIKE ?) AND " +
                           COLUMN_TYPE + " = ? AND " + COLUMN_STATUS + " = 0" +
                           " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        String searchPattern = "%" + keyword + "%";
        Cursor cursor = db.rawQuery(selectQuery, new String[]{searchPattern, searchPattern, searchPattern, String.valueOf(type)});
        
        if (cursor.moveToFirst()) {
            do {
                Item item = createItemFromCursor(cursor);
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return itemList;
    }

    public boolean deleteItem(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_ITEMS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
    
    public List<Item> getItemsByUserId(long userId) {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + 
                           " WHERE " + COLUMN_USER_ID + " = ?" +
                           " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});
        
        if (cursor.moveToFirst()) {
            do {
                Item item = createItemFromCursor(cursor);
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return itemList;
    }
    
    public boolean isItemOwnedByUser(long itemId, long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ITEMS, new String[]{COLUMN_ID}, 
                               COLUMN_ID + "=? AND " + COLUMN_USER_ID + "=?", 
                               new String[]{String.valueOf(itemId), String.valueOf(userId)}, 
                               null, null, null);
        
        boolean isOwned = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return isOwned;
    }

    public List<Item> getItemsByContact(String contactInfo) {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + 
                           " WHERE " + COLUMN_CONTACT_INFO + " = ?" +
                           " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{contactInfo});
        
        if (cursor.moveToFirst()) {
            do {
                Item item = createItemFromCursor(cursor);
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return itemList;
    }
    
    public boolean updateItemStatus(long itemId, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);
        
        int result = db.update(TABLE_ITEMS, values, COLUMN_ID + "=?", new String[]{String.valueOf(itemId)});
        db.close();
        return result > 0;
    }
    
    public List<Item> getResolvedItems() {
        List<Item> itemList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ITEMS + 
                           " WHERE " + COLUMN_STATUS + " = 1" +
                           " ORDER BY " + COLUMN_TIMESTAMP + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                Item item = createItemFromCursor(cursor);
                itemList.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return itemList;
    }
    
    public boolean updateUserInfo(long userId, String nickname, String contactInfo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NICKNAME, nickname);
        values.put(COLUMN_USER_CONTACT, contactInfo);
        
        int result = db.update(TABLE_USERS, values, COLUMN_ID + "=?", new String[]{String.valueOf(userId)});
        db.close();
        return result > 0;
    }
    
    private Item createItemFromCursor(Cursor cursor) {
        Item item = new Item();
        item.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
        item.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
        item.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)));
        item.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)));
        item.setContactInfo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTACT_INFO)));
        item.setImageUri(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI)));
        item.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)));
        item.setType(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TYPE)));
        item.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STATUS)));
        return item;
    }
} 