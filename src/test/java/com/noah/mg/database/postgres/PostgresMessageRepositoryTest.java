package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.MessageRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresMessageRepositoryTest extends MessageRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
