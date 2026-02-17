package org.example.serverSide.server.serverController;

import org.example.client.login.LoginResponse;
import org.example.serverSide.server.ConnectionToClient;
import org.example.serverSide.server.serverModel.*;
import org.example.serverSide.server.serverModel.repositories.AccountRepository;
import org.example.serverSide.server.serverModel.repositories.PersonRepository;
import org.example.serverSide.server.serverModel.repositories.RoleRepository;

import javax.sound.midi.SysexMessage;
import java.io.*;
import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountController {
    AccountRepository accountRepo;
    RoleRepository roleRepo;
    PersonRepository personRepo;
    public AccountController(AccountRepository accountRepo, RoleRepository roleRepo, PersonRepository personRepo) {
        this.accountRepo = accountRepo;
        this.roleRepo = roleRepo;
        this.personRepo = personRepo;
    }



    public void handleLogin(Object msg, ConnectionToClient client) throws IOException {

        if (!(msg instanceof ClientRequest req)) {
            System.out.println(" Not a ClientRequest");
            return;
        }

        if (!"LOGIN".equals(req.getAction())) {
            System.out.println("Not LOGIN action: " + req.getAction());
            return;
        }

        String datas = (String) req.getData();
        String[] data = datas.split(";");
        String username = data[0];
        String pass = data[1];
        System.out.println("Username: " + username);

        AccountWithPerson acc = accountRepo.findByUsername(username);
        System.out.println("Account found: " + (acc != null));

        if (acc == null) {
            System.out.println(" Account not found");
            sendSimpleResponse(client, false, "Account not found", null);
            return;
        }

        if (!acc.getActive()) {
            System.out.println("Account inactive");
            sendSimpleResponse(client, false, "Account is inactive", null);
            return;
        }

        boolean passwordValid = PasswordUtil.verify(pass, acc.getPasswordHash());
        System.out.println("Password valid: " + passwordValid);

        if (!passwordValid) {
            sendSimpleResponse(client, false, "Invalid password", null);
            return;
        }

        Role roles = roleRepo.findRoleByPersonId(acc.getPersonId());
        System.out.println("Role found: " + (roles != null ? roles.name() : "null"));

        testSerialization(acc, "AccountWithPerson");

        SessionUser user = new SessionUser(acc.getAccountId(), acc.getPersonId(), acc.getName(), roles);
        testSerialization(user, "SessionUser");

        LoginResponse response = new LoginResponse(true, "Login successful", user);
        testSerialization(response, "LoginResponse");


        client.setInfo("user", user);

        try {
            System.out.println("Attempting to send LoginResponse...");
            System.out.println("send to client " + response);
            client.sendToClient(response);
            System.out.println("LoginResponse sent successfully");
        } catch (Exception e) {
            System.err.println(" Failed to send LoginResponse: " + e.getMessage());
            e.printStackTrace();

            System.out.println("Falling back to simple response...");
            sendSimpleResponse(client, true, "Login successful", user);
        }

    }




    private void testSerialization(Object obj, String name) {
        if (obj == null) {
            return;
        }

        try {

            if (!(obj instanceof Serializable)) {
                return;
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(obj);
            oos.flush();
            byte[] bytes = baos.toByteArray();
            oos.close();


            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            ObjectInputStream ois = new ObjectInputStream(bais);
            Object deserialized = ois.readObject();
            ois.close();


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendSimpleResponse(ConnectionToClient client, boolean success,
                                    String message, SessionUser user) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", message);

            if (user != null) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("accountId", user.getAccountId());
                userMap.put("personId", user.getPersonId());
                userMap.put("name", user.getName());
                userMap.put("role", user.getRoles() != null ? user.getRoles().name() : "CLIENT");
                response.put("user", userMap);
            }

            System.out.println("Sending simple response...");
            client.sendToClient(response);

        } catch (Exception e) {
        }
    }


    public void handleAddAccount(ClientRequest req, ConnectionToClient client) {
        try {
            AccountWithPerson dto = (AccountWithPerson) req.getData();

            Person person = new Person(0, dto.getName(), dto.getEmail());
            personRepo.addPerson(person); // generates person_id

            Account account = new Account(
                    0,
                    person.getId(),
                    dto.getUsername(),
                    dto.getPasswordHash(),
                    dto.getActive()
            );
            System.out.println("Account created: " + account.getId());
            accountRepo.addAccount(account);

            Role role = Role.valueOf(dto.getRole());
            roleRepo.addRoleToPerson(person.getId(), role);

            client.sendToClient(
                    new ServerResponse("ADDED_ACC", "Account successfully added")
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




    public void handleUpdateAccount(ClientRequest req, ConnectionToClient client) {
        try {
            System.out.println("arrived here");
            AccountWithPerson updatedAcc = (AccountWithPerson) req.getData();
            System.out.println(updatedAcc.getName());
            accountRepo.updateAccount(updatedAcc);
            Role role = Role.valueOf(updatedAcc.getRole());
            System.out.println("Role updated: " + role);
            roleRepo.setRoleForPerson(updatedAcc.getPersonId(), role);
            client.sendToClient("Account successfully updated");////NOT OK
        } catch (IOException e) {
            System.err.println("Error updating account: " + e.getMessage());
        }
    }

    public void handleDeleteAccount(ClientRequest req, ConnectionToClient client) {
        try {
            int accountId = (int) req.getData();
            AccountWithPerson acc = accountRepo.findById(accountId);
            if (acc != null) {
                accountRepo.deleteAccount(accountId);
                personRepo.deletePerson(acc.getPersonId());

                client.sendToClient(new ServerResponse("ACC_DELETION", "Account successfully deleted"));
            } else {
                client.sendToClient(new ServerResponse("ACC_DELETION", "An error occurred while deleting account"));
            }
        } catch (IOException e) {
            System.err.println("Error deleting account: " + e.getMessage());
        }
    }

    public void handleGetAllAccounts(Object data, ConnectionToClient client) throws IOException {

        List<AccountWithPerson> all = accountRepo.findAll();
        ServerResponse serverResponse = new ServerResponse("ALL_ACCOUNTS", all);
        client.sendToClient(serverResponse);
        //Treat exceptions!!!!!!
    }
}
