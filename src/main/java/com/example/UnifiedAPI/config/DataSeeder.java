package com.example.UnifiedAPI.config;

import com.example.UnifiedAPI.util.AuthType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.UnifiedAPI.entity.ConnectorDefinition;
import com.example.UnifiedAPI.repository.ConnectorDefinitionRepository;

@Component
public class DataSeeder  implements CommandLineRunner{

	private final ConnectorDefinitionRepository connnectionDefRepo ;

	@Value("${amazon.client.id}")
	private String amazonClientId;

	@Value("${amazon.client.secret}")
	private String amazonClientSecret;

	public DataSeeder(ConnectorDefinitionRepository connnectionDefRepo) {
		super();
		this.connnectionDefRepo = connnectionDefRepo;
	}

	@Override
	public void run(String... args) throws Exception {
		// TODO Auto-generated method stub
		
		if(connnectionDefRepo.count()==0)
		{
			ConnectorDefinition conndef = new ConnectorDefinition();
			conndef.setName("Amazon Seller Central");
			conndef.setSlug("amazon");
			conndef.setCategory("E-commerce");
			conndef.setDescription("Sync orders, products, inventory and customers from your Amazon Seller Central account.");
			conndef.setAuthType(AuthType.OAUTH2);
			conndef.setLogoUrl("https://upload.wikimedia.org/wikipedia/commons/a/a9/Amazon_logo.svg");
			conndef.setSource("preBuilt");
			conndef.setTenant(null);
			conndef.setPublic(true);

			conndef.setAuthUrl("https://sellercentral.amazon.com/apps/authorize/consent");
			conndef.setTokenUrl("https://api.amazon.com/auth/o2/token");
			conndef.setClientId(amazonClientId);
			conndef.setClientSecret(amazonClientSecret);
			conndef.setApiAdapter("amazon_spapi");
			conndef.setOauthProvider("amazon");
			
			connnectionDefRepo.save(conndef);

			ConnectorDefinition mockConnector = new ConnectorDefinition();
			mockConnector.setSlug("mock");
			mockConnector.setName("Mock Connector (Testing)");
			mockConnector.setAuthType(AuthType.NONE);  // or whatever your enum has for "no auth"
			mockConnector.setApiAdapter("mock");
// oauth_provider stays null since no OAuth needed

			connnectionDefRepo.save(mockConnector);
			
			
		}
		
	}
	
	
	
	
}
