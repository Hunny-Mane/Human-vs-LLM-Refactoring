package com.puppycrawl.tools.checkstyle.checks.javadoc.abstractjavadoc;

/**
 * Container class to hold fields with complex Javadoc for testing purposes.
 */
class JavadocTestContainer {
    /** <p> <p> paraception </p> </p> */
    int field1;

    /**<li> paraTags should be opened</p> list isn't nested in parse tree </li>*/
    int field2;

    /**
     * <p> this paragraph is closed and would be nested in javadoc tree </p>
     * <li> list has an <p> unclosed para, but still the list would get nested </li>
     */
    int field3;

    /**
     * <li> Complete <p> nesting </p> </li>
     * <tr> Zero </p> nesting despite `tr` is closed </tr>
     */
    int field4;

    /**
     * <p> <a href="www.something.com">something</a> paragraph with `htmlTag` </p>
     * <p> <a href="www.something.com"/> Nested paragraph with `singletonTag` </p>
     * <li> Outer tag <li> Inner tag nested </li> not nested </li>
     */
    int field5;
}

public class InputAbstractJavadocNonTightHtmlTags2 {
    private final JavadocTestContainer container = new JavadocTestContainer();

    int getField1() { return container.field1; }

    /***/
    int getField2() { return container.field2; }

    /**
     * <p>This is a setter method.
     * And paraTag shall be nested in parse tree </p>
     * @param field2 <p> setter
     */
    void setField2(int field2) { container.field2 = field2; }

    /**
     * <p> paragraph with a <br>singletonElement. <hr> And it contains another. </p>
     * <li> List with singletonElement
     * <param name=mov value="~/imitation game.mp4"> <param name=allowfullscreen value=true> </li>
     * @return <tr> tr with <base href="www.something.com"> singletonElement </tr>
     *     <tr> nonTight </th>
     */
    private int getField3() { return container.field3; }

    /**
     * @param field3 <td> td with singletonElement <br/> </td>
     */
    private void setField3(int field3) { container.field3 = field3; }

    /**
     * <html> <bR> <Br> <BR> <Br/> <BR/> <bR/> </html>
     * <option> <INPut/> </option>
     * @return <tbody> <input/> <br> </tbody>
     */
    private int getField4() { return container.field4; }

    /**
     * <thead> <br> </thead>
     * <tfoot> <AREA ALT="alt" COORDS="100,0,200,50" HREF="/href/"> </tfoot>
     * <p> </p>
     * @param field4 value to which {@link #field4} is to be set to
     */
    private void setField4(int field4) { container.field4 = field4; }

    /**
     *  <p> <li> <TR> <Td> <tH> <body> <colGROUP> <DD> <dt> <Head> <HTML> <option> <tBody> <tHead>
     *      <tFoot>
     * @param field5 </p> value to which {@link #field5} is to be set to
     */
    private void setField5(int field5) { container.field5 = field5; }
}