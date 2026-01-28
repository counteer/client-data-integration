Before you do anythng, you have to start the client-data-repository project
After start, you can call it with:

`curl -v -X POST "http://localhost:9090/xml/users"  
  -H "Content-Type: application/xml" 
    -d '<User>
        <fullName>Alice Xerxes</fullName>
        <email>alice4@example.com</email>
        <active>true</active>
      </User>'`
