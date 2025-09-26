/* Johannes */
package exam.year.one;

public class LoginSingletonModel {
    private static LoginSingletonModel instans = new LoginSingletonModel();
    private boolean loggedin;
    private boolean admin;

    private LoginSingletonModel() {
        loggedin = false;
        admin = false;
    }

    public static LoginSingletonModel getInstance() {
        return instans;
    }

    public void setLoggedin(boolean loggedin) {
        this.loggedin = loggedin;
    }
    public void setAdmin(boolean admin) {
        this.admin = admin;
    }
    public boolean isAdmin() {
        return admin;
    }

}
