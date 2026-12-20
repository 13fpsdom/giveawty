GiveawayGamesTest and GiveawayLogicTest compile against stubs in tests/stubs (no Minecraft needed):

  javac -d out src/main/java/com/donutpay/{Giveaway,GameInfo,GameList,TwitchChat}.java \
    src/main/java/com/donutpay/games/*.java tests/stubs/com/donutpay/*.java \
    tests/stubs/net/minecraft/client/Minecraft.java tests/GiveawayGamesTest.java
  java -cp out com.donutpay.GiveawayGamesTest

GiveawayLogicTest.java declares class T (rename the file to T.java in a com/donutpay folder to compile it).
