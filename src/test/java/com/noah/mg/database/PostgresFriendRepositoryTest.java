package com.noah.mg.database;


class PostgresFriendRepositoryTest extends FriendRepositoryContract {

    @Override
    protected DataStore newStore() {
        return PostgresContracts.newStore();
    }

}
