package com.authzdiffer;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;

public class AuthzDiffer implements BurpExtension {

    @Override
    public void initialize(MontoyaApi montoyaApi) {

        montoyaApi.extension().setName("Authz Differ");

        montoyaApi.logging().logToOutput("Authz Differ has been successfully loaded!");

        montoyaApi.http().registerHttpHandler(new RequestLogger(montoyaApi));

        ProfileStore profiles = new ProfileStore();
        ResultsPanel resultsPanel = new ResultsPanel(montoyaApi);

        montoyaApi.userInterface().registerSuiteTab("Authz Differ", resultsPanel);

        montoyaApi.userInterface().registerContextMenuItemsProvider(
                new ReplayContextMenu(montoyaApi, new RequestReplayer(montoyaApi), profiles, resultsPanel)
        );
    }
}