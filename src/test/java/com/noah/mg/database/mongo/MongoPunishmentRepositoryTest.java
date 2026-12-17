package com.noah.mg.database.mongo;

import com.noah.mg.database.contract.PunishmentRepositoryContract;
import com.noah.mg.database.repository.DataStore;

class MongoPunishmentRepositoryTest extends PunishmentRepositoryContract {

    @Override
    protected DataStore newStore() {
        return MongoContracts.newStore();
    }

}
