package jp.cloudcasting.bijin.portal.parser.csv;

import lombok.Data;

import javax.persistence.metamodel.SingularAttribute;

@Data
public class BccCVSParserColumn {
    private SingularAttribute attribute;
    private String columnName;

    public BccCVSParserColumn(SingularAttribute attribute)
    {
        this.attribute = attribute;
    }

    public BccCVSParserColumn(String columnName) {
        this.columnName = columnName;
    }

    public boolean hasAttribute() {
        return !(attribute == null);
    }

    public String getColumnNameInUse() {
        return (attribute == null) ? columnName : attribute.getName();
    }
}
