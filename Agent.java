import java.util.ArrayList;
import java.util.List;

public class Agent {
    private String agentId;
    private String name;
    private String email;
    private List<House> listings = new ArrayList<>();

    public Agent(String agentId, String name, String email) {
        this.agentId = agentId;
        this.name = name;
        this.email = email;
    }

    public String getAgentId() { return agentId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<House> getListings() { return listings; }

    public void addListing(House h) { listings.add(h); }

    @Override
    public String toString() {
        return agentId + " | " + name + " | " + email + " | Listings: " + listings.size();
    }
}
