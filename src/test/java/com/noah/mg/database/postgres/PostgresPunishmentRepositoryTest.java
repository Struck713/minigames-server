package com.noah.mg.database.postgres;

import com.noah.mg.database.contract.PunishmentRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class PostgresPunishmentRepositoryTest extends PunishmentRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
