package com.christophermicallef.joketeller.services.agent;

import com.christophermicallef.joketeller.services.entity.JokeAgentSource;

public interface JokeTellerAgent {

    JokeAgentSource source();

    String tellJoke(String userMessage);
}
