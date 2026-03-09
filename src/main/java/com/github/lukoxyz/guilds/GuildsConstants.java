package com.github.lukoxyz.guilds;

import com.github.lukoxyz.guilds.model.guild.Guild;

public interface GuildsConstants {

    String GUILDS_TABLE = "guilds";
    String USERS_TABLE = "guild_users";

    String CREATE_GUILDS_TABLE_QUERY = String.format("create table if not exists %s (colorlessTag char(3) primary key not null, jsonString text not null);", GUILDS_TABLE);
    String CREATE_USERS_TABLE_QUERY = String.format("create table if not exists %s (name varchar(16) primary key not null, jsonString text not null);", USERS_TABLE);

    String SELECT_USER_QUERY = String.format("select jsonString from %s where name=?;", USERS_TABLE);
    String SELECT_USERS_QUERY = String.format("select jsonString from %s;", USERS_TABLE);

    String SELECT_GUILDS_QUERY = String.format("select jsonString from %s;", GUILDS_TABLE);

    String DELETE_GUILD_QUERY = String.format("delete from %s where colorlessTag=?;", GUILDS_TABLE);

    String REDIS_CHANNEL = "guild:redis";

    boolean FORCE_UPPERCASE_TAG = true;

    int MIN_TAG_LENGTH = 2;
    int MAX_TAG_LENGTH = 3;

    int MIN_NAME_LENGTH = 5;
    int MAX_NAME_LENGTH = 24;

    String CANNOT_PERFORM_FROM_CONSOLE = "§cEsta ação não pode ser executada pelo console.";

    String CANNOT_FIND_USER = "§cNão foi possível encontrar suas informações em nosso banco de dados.";
    String CANNOT_FIND_GUILD = "§cNão foi possível encontrar esta guilda em nosso banco de dados.";

    String WITHOUT_GUILD = "§cVocê não está em nenhuma guilda.";
    String IN_A_DIFFERENT_GUILD = "§cEste jogador não está em sua guilda.";
    
    String INSUFFICIENT_ROLE = "§cSeu cargo na guilda não permite que você execute esta ação.";
    
    String DELETE_GUILD = "§cA guilda em que você estava foi desfeita.";
    String LEAVE_GUILD = "§c%s saiu da guilda.";

    Guild.Role NONE_ROLE = Guild.Role.of(Integer.MIN_VALUE, "Nenhum");

    Guild.Role MEMBER_ROLE = Guild.Role.of(0, "Membro");
    Guild.Role FOUNDER_ROLE = Guild.Role.of(Integer.MAX_VALUE, "Fundador");

    String CREATING_ROLE_DATA = "role:create";

}
