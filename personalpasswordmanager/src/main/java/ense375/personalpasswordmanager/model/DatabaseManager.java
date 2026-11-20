package ense375.personalpasswordmanager.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DatabaseManager {
	
	private File database;
	
	public static final String TEXT_ENTRY_REGEX = "\\{username:\\\"(?<username>[^ \"]+)\\\";domain:\\\"(?<domain>[^ \"]+)\\\";password:\\\"(?<password>[A-Za-z0-9+/]+=*)\\\";created:(?<created>[0-9]+);lastModified:(?<modified>[0-9]+)\\}";
	public static final String TEXT_ENTRY_FORMAT = "{username:\"%s\";domain:\"%s\";password:\"%s\";created:%d;lastModified:%d}";
	
	public static final String TOTP_ENTRY_REGEX = "\\{username:\\\"(?<username>[^ \"]+)\\\";domain:\\\"(?<domain>[^ \"]+)\\\";secret:\\\"(?<secret>[A-Za-z0-9+/]+=*)\\\";recovery:\\[(?<recovery>(?:\\\"[A-Za-z0-9+/-]+=*\\\",)*(?:\\\"[A-Za-z0-9+/]+=*\\\"))?\\];created:(?<created>[0-9]+);lastModified:(?<modified>[0-9]+)\\}";
	public static final String TOTP_ENTRY_FORMAT = "{username:\"%s\";domain:\"%s\";secret:\"%s\";recovery:[%s];created:%d;lastModified:%d}";
	
	private String HEADER = "Personal Password Manager - ".concat(System.getProperty("user.name"));
	
	/**
	 * 
	 * Initialize a DatabaseManager instance. Creates the necessary folders to the database if they do not exist
	 * 
	 * @param datafile the Path to the database file for the program.
	 */
	public DatabaseManager(Path datafile) {
		this.database = datafile.toAbsolutePath().toFile();
		if (!database.getParentFile().exists()) database.getParentFile().mkdirs();
	}
	
	public boolean databaseExists() {
		return database.exists();
	}
	
	/**
	 * Check that the user-generated PrimaryKey instance successfully decrypts the database contents. (Password checker)
	 * 
	 * @param key PrimaryKey instance obtained from the ProgramPresenter
	 * @return true if the key successfully decrypts the database header contents, or if the database was newly created. Otherwise, return false.
	 */
	public boolean validateKey(PrimaryKey key) {
		if (key == null) return false;
		try {
			if (!database.exists()) {
				return writeDatabase(null, key);
			}
			BufferedReader reader = new BufferedReader(new FileReader(database));
			String entry = reader.readLine();
			reader.close();
			if (entry == null) return false;
			entry = key.decrypt(entry);
			if (entry == null) return false;
			if (entry.equals(HEADER)) return true;
			return false;
			
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	/**
	 * read the database using the primary key to decrypt the lines of the file, and return a list of object structured login entries
	 * 
	 * @param key primary key used by the ProgramPresenter; for decrypting the contents of the database file
	 * @return the list of login entries extracted from the database file; contents of each login entry remain encrypted. Or null if the database could not be read
	 */
	public List<LoginEntry> readDatabase(PrimaryKey key) {
		if (key == null) return null;
		ArrayList<String> database_buffer = new ArrayList<String>();
		try {
			if (!database.exists()) database.createNewFile();
			BufferedReader reader = new BufferedReader(new FileReader(database));
			String entry;
			while ((entry = reader.readLine()) != null) database_buffer.add(entry);
			reader.close();
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
		
		if (database_buffer.size() == 0) return new ArrayList<LoginEntry>();
		
		ArrayList<LoginEntry> entries = new ArrayList<LoginEntry>();
		
		String header = database_buffer.removeFirst();
		header = key.decrypt(header);
		if (header == null || !header.equals(HEADER)) return null;
		
		for (String buffer : database_buffer) {
			LoginEntry entry = extractLoginEntryFromDatabaseEntry(key.decrypt(buffer));
			if (entry == null) continue;
			entries.add(entry);
		}
		
		return entries;
	}
	
	/**
	 * write to the database using the primary key to encrypt the string representations of each login entry
	 * 
	 * @param key primary key used by the ProgramPresenter; for encrypting the contents of the database file
	 * @return true if the database was successfully written and encrypted to, false otherwise
	 */
	public boolean writeDatabase(List<LoginEntry> entries, PrimaryKey key) {
		if (key == null) return false;
		ArrayList<String> database_buffer = new ArrayList<String>();
		database_buffer.add(HEADER);
		if (entries != null) entries.forEach((entry) -> database_buffer.add(formatEntryForDatabaseWrite(entry)));
		String output_buffer = String.join("\n", database_buffer.stream().map((entry) -> key.encrypt(entry)).toList());
		
		try {
			BufferedWriter writer = new BufferedWriter(new FileWriter(database, false));
			writer.write(output_buffer);
			writer.close();
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
		
		return true;
	}
	
	/**
	 *  Convert the given login entry into the specific string representation for the database to write to the database file
	 * 
	 * @param entry the login entry to be converted into string form
	 * @return string representation of the login entry for encrypting, then writing to the database
	 * 
	 */
	public static String formatEntryForDatabaseWrite(LoginEntry entry) {
		if (entry == null) return null;
		if (entry instanceof TOTPLogin) {
			TOTPLogin login = (TOTPLogin) entry;
			return String.format(TOTP_ENTRY_FORMAT, login.getUsername(), login.getWebsiteDomain(), login.getKey(), String.join(",", login.getRecoveryKeys().stream().map((recovery) -> '\"' + recovery + '\"').toList()), login.getCreated(), login.getLastModified());
		} else {
			TextLogin login = (TextLogin) entry;
			return String.format(TEXT_ENTRY_FORMAT, login.getUsername(), login.getWebsiteDomain(), login.getPassword(), login.getCreated(), login.getLastModified());
		}
	}
	
	/**
	 *  Convert the given string representation of a login entry into a proper LoginEntry object instance
	 * 
	 * @param buffer the string value of the login entry from the database
	 * @return The generated LoginEntry object instance containing the data extracted from the string value. null if the string value is not of a valid structure
	 * 
	 */
	public static LoginEntry extractLoginEntryFromDatabaseEntry(String buffer) {
		if (buffer == null) return null;
		if (Pattern.matches(TEXT_ENTRY_REGEX, buffer)) {
			Matcher text_login_matcher = Pattern.compile(TEXT_ENTRY_REGEX).matcher(buffer);
			text_login_matcher.find();
			
			return new TextLogin(text_login_matcher.group("username"), text_login_matcher.group("domain"), text_login_matcher.group("password"), Long.parseLong(text_login_matcher.group("created")), Long.parseLong(text_login_matcher.group("modified")));
			
		} else if (Pattern.matches(TOTP_ENTRY_REGEX, buffer)) {
			Matcher totp_login_matcher = Pattern.compile(TOTP_ENTRY_REGEX).matcher(buffer);
			totp_login_matcher.find();
			
			List<String> recovery_keys = (totp_login_matcher.group("recovery") != null ? Arrays.stream(totp_login_matcher.group("recovery").split(",")).map(recovery -> recovery.substring(1, recovery.length()-1)).toList() : new ArrayList<String>());
			return new TOTPLogin(totp_login_matcher.group("username"), totp_login_matcher.group("domain"), totp_login_matcher.group("secret"), recovery_keys, Long.parseLong(totp_login_matcher.group("created")), Long.parseLong(totp_login_matcher.group("modified")));
			
		} else return null;
		
	}
	
}
