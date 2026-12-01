package ense375.personalpasswordmanager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import ense375.personalpasswordmanager.model.DatabaseManager;
import ense375.personalpasswordmanager.model.LoginEntry;
import ense375.personalpasswordmanager.view.EntryView;

@TestMethodOrder(OrderAnnotation.class)
public class IntegrationTests {
	
	
	static Path data_file = Path.of(System.getProperty("user.dir"), "database_test.bin");
	
	private static class ProgramPresenterInstance extends ProgramPresenter {
		
		public ProgramPresenterInstance() {
			logins = new ArrayList<LoginEntry>();
			database = new DatabaseManager(data_file);
		}
	}
	
	@BeforeAll
	static void setupTest() {
		if (data_file.toFile().exists()) data_file.toFile().delete();
	}
	
	@Test
	@Order(1)
	public void test_integration_createNewLogin() {
		ProgramPresenterInstance presenter = new ProgramPresenterInstance();
		presenter.initDatabase("correct_Password");
		
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		
		EntryView entry_view;
		
		entry_view = new EntryView(presenter, new Scanner("1\nmy_username\nwebsite.domain.ca\nmyG00dPas$$word\n"), new PrintStream(output));
		entry_view.createNewLogin();
		assertTrue(output.toString().contains("Login created."));
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("1\nmy_username\nwebsite.domain.ca\nmybadpassword\n"), new PrintStream(output));
		entry_view.createNewLogin();
		assertTrue(output.toString().contains("Could not create the login."));
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("2\nmy_username\nwebsite.domain.ca\nNV4UOMBQMRIGCJBEO5XXEZA=\nrecovery-key-1"), new PrintStream(output));
		entry_view.createNewLogin();
		assertTrue(output.toString().contains("Login created."));
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("2\nmy_username\nwebsite.domain.ca\nnot a secret key\nrecovery-key-1"), new PrintStream(output));
		entry_view.createNewLogin();
		assertTrue(output.toString().contains("The secret key must be of Base32 format."));
		output.reset();
		
	}
	
	@Test
	@Order(2)
	public void test_integration_showLoginEntry() {
		ProgramPresenterInstance presenter = new ProgramPresenterInstance();
		presenter.initDatabase("correct_Password");
		presenter.createNewTextLogin("my_username", "myG00dPa$$word", "website.domain.ca");
		presenter.createNewTextLogin("my_username_the_sequel", "myG00dPa$$word", "website.domain.ca");
		presenter.createNewTOTPLogin("my_other_username", "NV4UOMBQMRIGCJBEO5XXEZA=", "website2.domain.ca", new ArrayList<String>());
		
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		
		EntryView entry_view;

		entry_view = new EntryView(presenter, new Scanner(""), new PrintStream(output));
		entry_view.showLoginEntry(-5);
		assertTrue(output.toString().contains("Login not found."));
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("y\n"), new PrintStream(output));
		entry_view.showLoginEntry(1);
		assertTrue(output.toString().contains("my_username_the_sequel"));
		assertTrue(output.toString().contains("myG00dPa$$word"));
		assertTrue(output.toString().contains("website.domain.ca"));
		assertTrue(output.toString().contains("text"));
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("y\n"), new PrintStream(output));
		entry_view.showLoginEntry(2);
		assertTrue(output.toString().contains("my_other_username"));
		assertTrue(output.toString().contains("website2.domain.ca"));
		assertTrue(output.toString().contains("totp"));
		output.reset();
	}
	
	@Test
	@Order(3)
	public void test_integration_editExistingLogin() {
		ProgramPresenterInstance presenter = new ProgramPresenterInstance();
		presenter.initDatabase("correct_Password");
		presenter.createNewTextLogin("my_username", "myG00dPa$$word", "website.domain.ca");
		presenter.createNewTextLogin("my_username_the_sequel", "myG00dPa$$word", "website.domain.ca");
		presenter.createNewTOTPLogin("my_other_username", "NV4UOMBQMRIGCJBEO5XXEZA=", "website2.domain.ca", Arrays.asList("recovery-key-1"));
		presenter.createNewTOTPLogin("my_other_username", "NV4UOMBQMRIGCJBEO5XXEZA=", "website2.domain.ca", Arrays.asList("recovery-key-1"));
		presenter.createNewTOTPLogin("my_other_username", "NV4UOMBQMRIGCJBEO5XXEZA=", "website2.domain.ca", Arrays.asList("recovery-key-1"));
		presenter.createNewTOTPLogin("my_other_username", "NV4UOMBQMRIGCJBEO5XXEZA=", "website2.domain.ca", Arrays.asList());
		
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		
		EntryView entry_view;
		
		entry_view = new EntryView(presenter, new Scanner(""), new PrintStream(output));
		entry_view.editExistingLogin(-1);
		assertTrue(output.toString().isBlank());
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("myNewUsername\n\n"), new PrintStream(output));
		entry_view.editExistingLogin(1);
		assertTrue(output.toString().contains("Login updated."));
		{
			Map<String, String> login = presenter.getLogin(1);
			assertEquals("myNewUsername", login.get(ProgramPresenter.USERNAME));
			assertEquals("myG00dPa$$word", login.get(ProgramPresenter.PASSWORD));
		}
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("myNewUsername\nmy$newPa55word\n"), new PrintStream(output));
		entry_view.editExistingLogin(1);
		assertTrue(output.toString().contains("Login updated."));
		{
			Map<String, String> login = presenter.getLogin(1);
			assertEquals("myNewUsername", login.get(ProgramPresenter.USERNAME));
			assertEquals("my$newPa55word", login.get(ProgramPresenter.PASSWORD));
		}
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("\n\n\n"), new PrintStream(output));
		entry_view.editExistingLogin(2);
		assertTrue(output.toString().contains("Login updated."));
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("\n-\n\n"), new PrintStream(output));
		entry_view.editExistingLogin(3);
		assertTrue(output.toString().contains("Login updated."));
		{
			Map<String, String> login = presenter.getLogin(3);
			assertFalse(login.containsKey(ProgramPresenter.RECOVERY_KEY_PREFIX + "0"));
		}
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("\nmy-new-recovery-key\n\n"), new PrintStream(output));
		entry_view.editExistingLogin(4);
		assertTrue(output.toString().contains("Login updated."));
		{
			Map<String, String> login = presenter.getLogin(4);
			assertEquals("my-new-recovery-key", login.get(ProgramPresenter.RECOVERY_KEY_PREFIX + "0"));
		}
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("\nmy-new-recovery-key\n\n"), new PrintStream(output));
		entry_view.editExistingLogin(5);
		assertTrue(output.toString().contains("Login updated."));
		{
			Map<String, String> login = presenter.getLogin(5);
			assertEquals("my-new-recovery-key", login.get(ProgramPresenter.RECOVERY_KEY_PREFIX + "0"));
		}
		output.reset();
	}
	
	@Test
	@Order(4)
	public void test_integration_deleteLoginEntry() {
		ProgramPresenterInstance presenter = new ProgramPresenterInstance();
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		
		EntryView entry_view;
		
		entry_view = new EntryView(presenter, new Scanner("yes\n"), new PrintStream(output));
		assertFalse(entry_view.deleteLoginEntry(0));
		output.reset();
		
		presenter.initDatabase("correct_Password");
		presenter.createNewTextLogin("my_username", "myG00dPa$$word", "website.domain.ca");
		presenter.createNewTextLogin("my_username_the_sequel", "myG00dPa$$word", "website.domain.ca");
		presenter.createNewTOTPLogin("my_other_username", "NV4UOMBQMRIGCJBEO5XXEZA=", "website2.domain.ca", Arrays.asList("recovery-key-1"));
		
		
		entry_view = new EntryView(presenter, new Scanner("yes\n"), new PrintStream(output));
		entry_view.deleteLoginEntry(-1);
		assertTrue(output.toString().contains("Could not delete the login."));
		output.reset();
		
		entry_view = new EntryView(presenter, new Scanner("yes\n"), new PrintStream(output));
		entry_view.deleteLoginEntry(2);
		assertTrue(output.toString().contains("Login deleted."));
		output.reset();
	}
	
}
