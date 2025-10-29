package com.javamastery.currency.client;

import com.javamastery.currency.adapter.CurrencyResponseAdapter;
import java.util.Optional;

public interface ExternalClient {

  Optional<CurrencyResponseAdapter> getClientResponse();

}
