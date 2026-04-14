import java.util.concurrent.locks.ReentrantLock;

public class TransferService {

    public void transfer(Account from, Account to, Account amount) {
        Account firstLock = from.getId() < to.getId() ? from : to;
        Account secondLock = from.getId() < to.getId() ? to : from;
        synchronized (firstLock) {
            try{
                Thread.sleep(10);
            }catch(InterruptedException e){
                e.printStackTrace();
            }
            synchronized (secondLock) {
                if (from.getBalance() >= amount.getBalance()) {
                    from.setBalance(from.getBalance() - amount.getBalance());
                    to.setBalance(to.getBalance() + amount.getBalance());

                }
            }
        }
    }
}