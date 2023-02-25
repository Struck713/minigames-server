package com.noah.mg.cosmetics.hat;

import com.noah.mg.cosmetics.Cosmetic;
import com.noah.mg.cosmetics.CosmeticAdapter;
import com.noah.mg.cosmetics.CosmeticType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.UUID;

public class Hat implements Cosmetic {

    private static final HatAdapter HAT_ADAPTER = new HatAdapter();

    public static final Hat NUTELLA = new Hat("Nutella", "It's healthy.. right?", "Food", Rarity.COMMON, "515dcb2da02cf734829e1e273e3025617d8071516f953251b52545da8d3e8db8");
    public static final Hat BREAD = new Hat("Bread", "Broken for you.", "Food", Rarity.UNCOMMON, "f3487d457f9062d787a3e6ce1c4664bf7402ec67dd111256f19b38ce4f670");
    public static final Hat CHEESE = new Hat("Cheese", "Man, that is cheesalicious!", "Food", Rarity.RARE, "955d611a878e821231749b2965708cad942650672db09e26847a88e2fac2946");
    public static final Hat PANCAKES = new Hat("Pancakes", "TASTY PANCAKES!", "Food", Rarity.COMMON, "347f4f5a74c6691280cd80e7148b49b2ce17dcf64fd55368627f5d92a976a6a8");
    public static final Hat CAKE = new Hat("Cake", "its a lie", "Food", Rarity.EPIC, "4561ded8d8385b913a091aef4783fccbfd3d38edd90b2e89b723b5a57434bf4");
    public static final Hat MUFFIN = new Hat("Muffin", "Do you have room for a muffin?", "Food", Rarity.UNCOMMON, "343216b3ad2f4757a23c3a24cdaf8ce87bc421d4b6e8bc2ce642aa4803e99");
    public static final Hat OREO = new Hat("Oreo", "The outside is good but the inside is better.", "Food", Rarity.RARE, "dfd71e20fc50abf0de2ef7decfc01ce27ad51955759e072ceaab96355f594f0");
    public static final Hat MELON = new Hat("Melon", "WATERMELONE", "Food", Rarity.RARE, "241412b8c6fd57e4e162166ddfd74b148a596f9eb1d1593c0469638c8d714");
    public static final Hat MELON_WITH_MISSING_CHUNK = new Hat("Half Eaten Melon", "Why does this melon look like the Apple logo?", "Food", Rarity.UNCOMMON, "7e96cedc8b5683bea01673936b6ea96fe948a2b6cb444dc29e1fcff4d2e2cf4");
    public static final Hat CARVED_PUMPKIN = new Hat("Carved Pumpkin", "BOO!", "Food", Rarity.UNCOMMON, "fec415d702f3292a82f1471c8794cf63122d449d28ab886d4dc58fafd66");
    public static final Hat STRAWBERRY = new Hat("Strawberry", "This is berry straw!", "Food", Rarity.COMMON, "cbc826aaafb8dbf67881e68944414f13985064a3f8f044d8edfb4443e76ba");
    public static final Hat TACO = new Hat("Taco", "Taco bout' it.", "Food", Rarity.RARE, "98ced74a22021a535f6bce21c8c632b273dc2d9552b71a38d57269b3538cf");
    public static final Hat FRENCH_FRIES = new Hat("French Fries", "Exercise? I thought you said extra fries..", "Food", Rarity.RARE, "a0eacac41a9eaf051376ef2f959701e1bbe1bf4aa6715adc34b6dc29a13ea9");
    public static final Hat POPCORN = new Hat("Popcorn", "Tastes better cooked..", "Food", Rarity.LEGENDARY, "1497b147cfae52205597f72e3c4ef52512e9677020e4b4fa7512c3c6acdd8c1");
    public static final Hat ORANGE = new Hat("Orange", "Orange you glad to see me?", "Food", Rarity.COMMON, "87b3d291d3b99bcd4c37a1839dc160d885ecd4e237b3aea1baf0adbb1775cd64");
    public static final Hat APPLE = new Hat("Apple", "Steve would be proud.", "Food", Rarity.COMMON, "35e2e0959712dcd3357cc3cea85f99b3fd8097855c754b9b171f963514225d");
    public static final Hat CHOCOLATE = new Hat("Chocolate", "I'm kookoo for coco", "Food", Rarity.COMMON, "819f948d17718adace5dd6e050c586229653fef645d7113ab94d17b639cc466");
    public static final Hat BURGER = new Hat("Burger", "I used to be a cow.", "Food", Rarity.COMMON, "a411cb54aaa1e3db555c785f6b75be1bf8e68b28e5cfc59c9a876894f61cdc17");

    public static final Hat POKEBALL = new Hat("Pokeball", "GOTTA CATCH EM' ALL", "Games", Rarity.UNCOMMON, "d43d4b7ac24a1d650ddf73bd140f49fc12d2736fc14a8dc25c0f3f29d85f8f");
    public static final Hat COMPANION_CUBE = new Hat("Companion Cube", "<3", "Games", Rarity.COMMON, "5175bdf47aea1a4bf1d349be6b7fa4ab37f479672f4c43aca57511b427ab4");
    public static final Hat YOSHI = new Hat("Yoshi", "Yooooshi!", "Games", Rarity.RARE, "671ebc11bdd151410da70d931259c4e969528e6f5889e9c4bb2dd763b9eafd");
    public static final Hat SOLVED_RUBIX_CUBE = new Hat("Solved Rubix Cube", "Come on! I wanna be mixed up.", "Games", Rarity.LEGENDARY, "8f1a277beb9e4faa6e7e356c74786e966155736a6858bf5bb5ad29df5bab61a1");
    public static final Hat MIXED_RUBIX_CUBE = new Hat("Mixed Rubix Cube", "43,252,003,274,489,856,000", "Games", Rarity.LEGENDARY, "5d86e7bd28c146f71514c782cac055860d1f372b4a9be3fe65cfe1104733ba");
    public static final Hat ADVANCED_RUBIX_CUBE = new Hat("Advanced Rubix Cube", "It just looks better than the original..", "Games", Rarity.EPIC, "8f9233c1247e03e9fd27742737e79e4ccebd225a9b059d596d5cd34e26f2165");
    public static final Hat GOOMBA = new Hat("Goomba", "Watch out for Mario!", "Games", Rarity.COMMON, "de6217128c9878390e53c96b8137012249a7ca6896c303c5fb782ace59d9e4a");
    public static final Hat BASKETBALL = new Hat("Basketball", "Kobe is always proud.", "Games", Rarity.COMMON, "edf84715a64dc45586f7a6079f8e49a9477c0fe96589b4cfd71cba32254ac8");
    public static final Hat MERIO = new Hat("Mario", "ITS A ME!", "Games", Rarity.UNCOMMON, "dba8d8e53d8a5a75770b62cce73db6bab701cc3de4a9b654d213d54af9615");

    public static final Hat MIKE_WAZ = new Hat("Mike Wazowski", "Get up, Sulley!", "Movies", Rarity.RARE, "9f333013b47e64cde5b147105996dda3d23edf928bdfde7c2f79f147b3e9c791");
    public static final Hat DOCTOR_STRANGE = new Hat("Doctor Strange", "The protector of your reality.", "Movies", Rarity.EPIC, "6d85d5bcae13cd8edaf4759df66cf63e88a10be901914ac8938ba90dd9f5d297");
    public static final Hat IRON_MAN_50 = new Hat("Iron Man (Mark 50)", "I am Iron Man.", "Movies", Rarity.UNCOMMON, "afb6830ec506f040ad4a24fa2c75a8baf9cced485ad1014c21b63cd4e1cf1246");
    public static final Hat BATMAN = new Hat("Batman", "I am Batman.", "Movies", Rarity.EPIC, "f256f71735ef458581c9dacf394185eed9b33cb6ec5cd594a57153a8b566560");;

    public static final Hat STICKY_PISTON = new Hat("Sticky Piston", "It really does stick!", "Blocks", Rarity.COMMON, "7ca4d218df9d32cd47d9c1d294877122be5919b418a6cc3d089162b133f2db");
    public static final Hat SEA_LANTERN = new Hat("Sea Lantern", "Put me on! I really light up a room.", "Blocks", Rarity.RARE, "a62ddbec8fa9d3228c90cf87e4e7bc0a8ee2bcf8b1c77896eb97f3830a5d6e");
    public static final Hat DIRT = new Hat("Dirt", "Add some water, it will become mud.", "Blocks", Rarity.LEGENDARY, "1ab43b8c3d34f125e5a3f8b92cd43dfd14c62402c33298461d4d4d7ce2d3aea");
    public static final Hat SLIME_BLOCK = new Hat("Slime Block", "Yucky, yucky, yuck!", "Blocks", Rarity.EPIC, "6b1e7957feb8551241fa1e9181356bc0df56a23323614a88ca5fed4dcbf6c2e");
    public static final Hat TNT = new Hat("TNT", "KABOOOM!", "Blocks", Rarity.EPIC, "3af59776f2f03412c7b5947a63a0cf283d51fe65ac6df7f2f882e08344565e9");
    public static final Hat CRAFTING_TABLE = new Hat("Crafting Table", "It make thing.", "Blocks", Rarity.UNCOMMON, "ad2c0cedfc32e3beee955cabd66fd4d765eeda3adcc84bc451c9fdbecf3cb7c2");
    public static final Hat IRON_BLOCK = new Hat("Iron Block", "Stronger than steel- wait..", "Blocks", Rarity.COMMON, "68de28a62441c384a4832621255a19de8712d770635ef6f58444e6547ed00d88");
    public static final Hat GRASS_BLOCK = new Hat("Grass Block", "Could it really be? The Green Top??", "Blocks", Rarity.LEGENDARY, "c95d37993e594082678472bf9d86823413c250d4332a2c7d8c52de4976b362");

    public static final Hat MISSING_TEXTURE = new Hat("Missing Texture", "Alright! Where did it go?", "Fun", Rarity.COMMON, "e9eb9da26cf2d3341397a7f4913ba3d37d1ad10eae30ab25fa39ceb84bc");
    public static final Hat SPACE_HELMET = new Hat("Space Helmet", "One small step for man...", "Fun", Rarity.UNCOMMON, "302e22f6503c363df69bf9e9448fe89d2f05bae30534b8bb19d268f0989b96");
    public static final Hat LAMP = new Hat("Lamp", "This is not a lamp.", "Fun", Rarity.LEGENDARY, "1528be6d4263dadce613a7bbc0423aa76a39c74846702fa85c2787a7f53c4");
    public static final Hat SCARED = new Hat("Scared Face", "AHHH!", "Fun", Rarity.COMMON, "636e26c44659e8148ed58aa79e4d60db595f426442116f81b5415c2446ed8");
    public static final Hat ANGEL = new Hat("Angel Face", "AHHH!", "Fun", Rarity.COMMON, "3e1debc73231f8ed4b69d5c3ac1b1f18f3656a8988e23f2e1bdbc4e85f6d46a");
    public static final Hat EMBARRASED = new Hat("Embarrased Face", "Stop it, I'm blushing!", "Fun", Rarity.COMMON, "f720df911c052377065408db78a25c678f791eb944c063935ae86dbe51c71b");
    public static final Hat KISSY = new Hat("Kissy Face", "Smoochy Smoochy!!", "Fun", Rarity.COMMON, "545bd18a2aaf469fad72e52cde6cfb02bfbaa5bfed2a8151277f779ebcdcec1");
    public static final Hat SAD = new Hat("Sad Face", "Boo hoo", "Fun", Rarity.COMMON, "14968ac5af3146826fa2b0d4dd114fda197f8b28f4750553f3f88836a21fac9");
    public static final Hat COOL = new Hat("Cool Face", "Rad bro.", "Fun", Rarity.COMMON, "868f4cef949f32e33ec5ae845f9c56983cbe13375a4dec46e5bbfb7dcb6");
    public static final Hat SURPRISED = new Hat("Surprised Face", "WHAT THE F-", "Fun", Rarity.COMMON, "bc2b9b9ae622bd68adff7180f8206ec4494abbfa130e94a584ec692e8984ab2");
    public static final Hat DEAD = new Hat("Dead Face", "You're literally killing me.", "Fun", Rarity.COMMON, "b371e4e1cf6a1a36fdae27137fd9b8748e6169299925f9af2be301e54298c73");
    public static final Hat WINK = new Hat("Wink Face", "Gotcha!", "Fun", Rarity.COMMON, "f4ea2d6f939fefeff5d122e63dd26fa8a427df90b2928bc1fa89a8252a7e");
    public static final Hat MUSTACHE = new Hat("Mustache Face", "I mustache you a question!","Fun", Rarity.COMMON, "3636f2724aa6aa4de7ac46c19f3c845fb14847a518c8f7e03d792c82effb1");
    public static final Hat SMILE = new Hat("Smile Face", ":)", "Fun", Rarity.COMMON, "52e98165deef4ed621953921c1ef817dc638af71c1934a4287b69d7a31f6b8");

    public static final Hat BLAZE = new Hat("Blaze", "It's lit.", "Mobs", Rarity.UNCOMMON, "b78ef2e4cf2c41a2d14bfde9caff10219f5b1bf5b35a49eb51c6467882cb5f0");
    public static final Hat CAVE_SPIDER = new Hat("Cave Spider", "I picked my poison..", "Mobs", Rarity.COMMON, "41645dfd77d09923107b3496e94eeb5c30329f97efc96ed76e226e98224");
    public static final Hat GHAST = new Hat("Ghast", "I think I am gonna cry.. :(", "Mobs", Rarity.EPIC, "8b6a72138d69fbbd2fea3fa251cabd87152e4f1c97e5f986bf685571db3cc0");
    public static final Hat ZOMBIE_PIGMAN = new Hat("Zombie Pigman", "When you're a pig and get struck by lightning.. lol?","Mobs", Rarity.RARE, "74e9c6e98582ffd8ff8feb3322cd1849c43fb16b158abb11ca7b42eda7743eb");
    public static final Hat ENDERMAN = new Hat("Enderman", "Teleport like boom boom!", "Mobs", Rarity.LEGENDARY, "7a59bb0a7a32965b3d90d8eafa899d1835f424509eadd4e6b709ada50b9cf");
    public static final Hat HEROBRINE = new Hat("Herobrine", "I can see youuuuu! :>", "Mobs", Rarity.LEGENDARY, "98b7ca3c7d314a61abed8fc18d797fc30b6efc8445425c4e250997e52e6cb");
    public static final Hat PENGUIN = new Hat("Penguin", "It's soooooo cute!", "Mobs", Rarity.COMMON, "d3c57facbb3a4db7fd55b5c0dc7d19c19cb0813c748ccc9710c714727551f5b9");
    public static final Hat GUARDIAN = new Hat("Guardian", "Gwen is cooler than you.", "Mobs", Rarity.COMMON, "932c24524c82ab3b3e57c2052c533f13dd8c0beb8bdd06369bb2554da86c123");
    public static final Hat POLAR_BEAR = new Hat("Polar Bear", "rawr", "Mobs", Rarity.UNCOMMON, "d46d23f04846369fa2a3702c10f759101af7bfe8419966429533cd81a11d2b");
    public static final Hat HORSE = new Hat("Horse", "neigh", "Mobs", Rarity.EPIC, "61902898308730c4747299cb5a5da9c25838b1d059fe46fc36896fee662729");
    public static final Hat CAT = new Hat("Cat", "MEOWWWWWW", "Mobs", Rarity.UNCOMMON, "f19ad0af4997477017a0891dce967a4671d3ffea9f45c212db21f8e14");
    public static final Hat DOGE = new Hat("Doge", "He fight.", "Mobs", Rarity.RARE, "9c4f399b3cd67155c257d23ea916afbc02800d7210c0b4735fe71dd870cffc95");

    public static final Hat UGANDAN_KNUCKLES = new Hat("Ugandan Knuckles", "Do you know.. that this meme is dead?", "People", Rarity.LEGENDARY, "a879a3d4ff8ae8a7b5ba2a789711341b794cd31cc56eefbe0a252261cc3bef3");
    public static final Hat HEROBRINE_ON_PLATE = new Hat("Head On Plate", "Dinner is served!", "People", Rarity.LEGENDARY, "7a3051842c20dafb114cbd22063da1d1d9c8045ab7334f27977a356577aa7305");
    public static final Hat SPOODERMAN = new Hat("Spooderman", "Spooderman, Spooderman!", "People", Rarity.UNCOMMON, "9f2f7ebd9e263c939f54f939c9e2bcb18d4431f5577c389d6cbcf1371b11d");
    public static final Hat SHREK = new Hat("Shrek", "GET OUT OF MY SWAMP!", "People", Rarity.RARE, "4868dd50bcb73c47c4aaee75c7eb3c7097885d4a9dd34a57c8ca48de3b76598a");
    public static final Hat SANTA = new Hat("Santa", "Ho-ho-hold up! I'm in here?", "People", Rarity.UNCOMMON, "14e424b1676feec3a3f8ebade9e7d6a6f71f7756a869f36f7df0fc182d436e");
    public static final Hat GOLDEN_STEVE = new Hat("Golden Steve", "Your prayers are answered.", "People", Rarity.EPIC, "3bb612eb495ede2c5ca5178d2d1ecf1ca5a255d25dfc3c254bc47f6848791d8");
    public static final Hat EMERALD_STEVE = new Hat("Emerald Steve", "It's BIGGER... It's BADDER!", "People", Rarity.EPIC, "b5b656da666d2759e8195642142e119e6585852c6619e2ad79ae2ad181465");
    public static final Hat SCATTERED_STEVE = new Hat("Scattered Steve", "Acne cream can't even fix this..", "People", Rarity.UNCOMMON, "7e779896564716f33fe28a3703ca1fcb0952790c1c17848702cd9c6af1ad");

    public static final Hat STRUCK713 = new Hat("Struck713", "It's always cool when you get to play as the developer!", "Staff", Rarity.LEGENDARY, "348f70d56e40c16984ed85c15c583a48cd46d34ef2df2c444c9177b72fc2ea32");
    //public static final Hat MIKE70387 = new Hat("Mike70387", "MIKE SMASH!!", "Staff", Rarity.LEGENDARY, "f18e5d3917fc3fa1609530121bc15dcb71fbe22792fdb911ee95ea7e165ea");
    //public static final Hat FOUR_4 = new Hat("four_4", "woooooooooooooo particle yay", "Staff", Rarity.LEGENDARY, "882251c60c72a79adc211d7cedf57d18b4e17c50f83dec67493130d06b27b01a");

    public static final Hat QUESTION = new Hat("Question", "???","Miscellaneous", Rarity.EPIC, "5163dafac1d91a8c91db576caac784336791a6e18d8f7f62778fc47bf146b6");
    public static final Hat POOP = new Hat("Poop", "I look like crap today.", "Miscellaneous", Rarity.RARE, "9b3b1f785f01753c45ef97fcffffb3f52658ffceb17ad3f7b592945c6df2fa");
    public static final Hat PINE_CONE = new Hat("Pine Cone", "Why do people always call me \"Cone head\"", "Miscellaneous", Rarity.UNCOMMON, "1988ec65c51a85772c8d86d74ea8e0e572523bf8edc8cba5ad11952fbebe660");
    public static final Hat NO_ENTRY = new Hat("No Entry", "You may not enter.", "Miscellaneous", Rarity.RARE, "6f04b292ad948c0e9f0d33c64f131f32e3c5188456f778745a00f2b4b5ad0359");
    public static final Hat BRAIN_IN_A_JAR = new Hat("Brain In A Jar", "I c","Miscellaneous", Rarity.UNCOMMON, "ea0a3db3762d9c4e99acd1304b60828d178f6e657bcffdab9a76e0da319659b");

    private String name;
    private String description;
    private String category;
    private Cosmetic.Rarity rarity;

    private String skin;
    private PlayerProfile profile;

    private Hat(String name, String description, String category, Rarity rarity, String skin) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.rarity = rarity;
        this.skin = skin;
    }

    @Override
    public Material getMaterial() {
        return Material.PLAYER_HEAD;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public String getCategory() {
        return this.category;
    }

    @Override
    public Rarity getRarity() {
        return this.rarity;
    }

    @Override
    public CosmeticType getType() {
        return CosmeticType.HAT;
    }

    @Override
    public CosmeticAdapter getAdapter() {
        return Hat.HAT_ADAPTER;
    }

    @Override
    public ItemStack getItem() {
        ItemStack itemStack = Cosmetic.super.getItem();
        SkullMeta skullMeta = (SkullMeta) itemStack.getItemMeta();
        skullMeta.setOwnerProfile(this.getProfile());
        itemStack.setItemMeta(skullMeta);
        return itemStack;
    }

    public URL getURL() {
        try {
            return new URL("http://textures.minecraft.net/texture/" + this.skin);
        } catch (MalformedURLException e) {
            System.out.println("Malformed url for hat: " + this.getName());
        }
        return null;
    }

    public PlayerProfile getProfile() {
        if (this.profile == null) {
            this.profile = Bukkit.createPlayerProfile(UUID.randomUUID());
            PlayerTextures properties = this.profile.getTextures();
            properties.clear();
            properties.setSkin(this.getURL());
            this.profile.setTextures(properties);
        }
        return profile;
    }

}
