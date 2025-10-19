package jp.cloudcasting.bijin.common.enums;

public enum ExternalSystem {
    WITHLAB("withlab","withgirl-regist@cloudcasting.jp","withlab"),
    ANEHIME("anehime","cocreco-regist@cloudcasting.jp", "Aneひめ");

    private final String id;
    final String mailRecipients;
    final String name;

     ExternalSystem(String id, String mail, String name) {
        this.id = id;
        this.mailRecipients = mail;
        this.name = name;
    }

    public static String getMailbyId(String id) {
        if (id != null) {
            for (ExternalSystem externalSystem : values()) {
                if (externalSystem.id.equals(id)) {
                    return externalSystem.mailRecipients;
                }
            }
        }
        return null;
    }

    public static String getNamebyId(String id) {
        if (id != null) {
            for (ExternalSystem externalSystem : values()) {
                if (externalSystem.id.equals(id)) {
                    return externalSystem.name;
                }
            }
        }
        return null;
    }

}
