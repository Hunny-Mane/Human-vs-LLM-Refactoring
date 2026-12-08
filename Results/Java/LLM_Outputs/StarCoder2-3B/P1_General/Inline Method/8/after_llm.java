t.get( 0 );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        assertEquals( "seven", one.get( 6 ) );
        assertEquals( "eight", one.get( 7 ) );
        assertEquals( "nine", one.get( 8 ) );
        assertEquals( "ten", one.get( 9 ) );
    }

    @Test
    public void testMap() {
        Map<String, String> map = new HashMap<>();
        map.put( "one", "one" );
        map.put( "two", "two" );
        map.put( "three", "three" );
        map.put( "four", "four" );
        map.put( "five", "five" );
        map.put( "six", "six" );
        map.put( "seven", "seven" );
        map.put( "eight", "eight" );
        map.put( "nine", "nine" );
        map.put( "ten", "ten" );

        List<String> list = Arrays.asList( map.values().toArray( new String[0] ) );
        assertEquals( "one", list.get( 0 ) );
        assertEquals( "two", list.get( 1 ) );
        assertEquals( "three", list.get( 2 ) );
        assertEquals( "four", list.get( 3 ) );
        assertEquals( "five", list.get( 4 ) );
        assertEquals( "six", list.get( 5 ) );
        assertEquals( "seven", list.get( 6 ) );
        assertEquals( "eight", list.get( 7 ) );
        assertEquals( "nine", list.get( 8 ) );
        assertEquals( "ten", list.get( 9 ) );
    }

    @Test
    public void testList() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ) );
        assertEquals( "one", one.get( 0 ) );
        List<String> two = Arrays.asList( list.get( 1 ) );
        assertEquals( "two", two.get( 0 ) );
        List<String> three = Arrays.asList( list.get( 2 ) );
        assertEquals( "three", three.get( 0 ) );
        List<String> four = Arrays.asList( list.get( 3 ) );
        assertEquals( "four", four.get( 0 ) );
        List<String> five = Arrays.asList( list.get( 4 ) );
        assertEquals( "five", five.get( 0 ) );
        List<String> six = Arrays.asList( list.get( 5 ) );
        assertEquals( "six", six.get( 0 ) );
        List<String> seven = Arrays.asList( list.get( 6 ) );
        assertEquals( "seven", seven.get( 0 ) );
        List<String> eight = Arrays.asList( list.get( 7 ) );
        assertEquals( "eight", eight.get( 0 ) );
        List<String> nine = Arrays.asList( list.get( 8 ) );
        assertEquals( "nine", nine.get( 0 ) );
        List<String> ten = Arrays.asList( list.get( 9 ) );
        assertEquals( "ten", ten.get( 0 ) );
    }

    @Test
    public void testList2() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        List<String> two = Arrays.asList( list.get( 2 ), list.get( 3 ) );
        assertEquals( "three", two.get( 0 ) );
        assertEquals( "four", two.get( 1 ) );
        List<String> three = Arrays.asList( list.get( 4 ), list.get( 5 ) );
        assertEquals( "five", three.get( 0 ) );
        assertEquals( "six", three.get( 1 ) );
        List<String> four = Arrays.asList( list.get( 6 ), list.get( 7 ) );
        assertEquals( "seven", four.get( 0 ) );
        assertEquals( "eight", four.get( 1 ) );
        List<String> five = Arrays.asList( list.get( 8 ), list.get( 9 ) );
        assertEquals( "nine", five.get( 0 ) );
        assertEquals( "ten", five.get( 1 ) );
    }

    @Test
    public void testList3() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        List<String> two = Arrays.asList( list.get( 3 ), list.get( 4 ), list.get( 5 ) );
        assertEquals( "four", two.get( 0 ) );
        assertEquals( "five", two.get( 1 ) );
        assertEquals( "six", two.get( 2 ) );
        List<String> three = Arrays.asList( list.get( 6 ), list.get( 7 ), list.get( 8 ) );
        assertEquals( "seven", three.get( 0 ) );
        assertEquals( "eight", three.get( 1 ) );
        assertEquals( "nine", three.get( 2 ) );
        List<String> four = Arrays.asList( list.get( 9 ) );
        assertEquals( "ten", four.get( 0 ) );
    }

    @Test
    public void testList4() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        List<String> two = Arrays.asList( list.get( 4 ), list.get( 5 ), list.get( 6 ), list.get( 7 ) );
        assertEquals( "five", two.get( 0 ) );
        assertEquals( "six", two.get( 1 ) );
        assertEquals( "seven", two.get( 2 ) );
        assertEquals( "eight", two.get( 3 ) );
        List<String> three = Arrays.asList( list.get( 8 ), list.get( 9 ) );
        assertEquals( "nine", three.get( 0 ) );
        assertEquals( "ten", three.get( 1 ) );
    }

    @Test
    public void testList5() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        List<String> two = Arrays.asList( list.get( 5 ), list.get( 6 ), list.get( 7 ), list.get( 8 ), list.get( 9 ) );
        assertEquals( "six", two.get( 0 ) );
        assertEquals( "seven", two.get( 1 ) );
        assertEquals( "eight", two.get( 2 ) );
        assertEquals( "nine", two.get( 3 ) );
        assertEquals( "ten", two.get( 4 ) );
    }

    @Test
    public void testList6() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ), list.get( 5 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        List<String> two = Arrays.asList( list.get( 6 ), list.get( 7 ), list.get( 8 ), list.get( 9 ) );
        assertEquals( "seven", two.get( 0 ) );
        assertEquals( "eight", two.get( 1 ) );
        assertEquals( "nine", two.get( 2 ) );
        assertEquals( "ten", two.get( 3 ) );
    }

    @Test
    public void testList7() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ), list.get( 5 ), list.get( 6 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        assertEquals( "seven", one.get( 6 ) );
        List<String> two = Arrays.asList( list.get( 7 ), list.get( 8 ), list.get( 9 ) );
        assertEquals( "eight", two.get( 0 ) );
        assertEquals( "nine", two.get( 1 ) );
        assertEquals( "ten", two.get( 2 ) );
    }

    @Test
    public void testList8() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ), list.get( 5 ), list.get( 6 ), list.get( 7 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        assertEquals( "seven", one.get( 6 ) );
        assertEquals( "eight", one.get( 7 ) );
        List<String> two = Arrays.asList( list.get( 8 ), list.get( 9 ) );
        assertEquals( "nine", two.get( 0 ) );
        assertEquals( "ten", two.get( 1 ) );
    }

    @Test
    public void testList9() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ), list.get( 5 ), list.get( 6 ), list.get( 7 ), list.get( 8 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        assertEquals( "seven", one.get( 6 ) );
        assertEquals( "eight", one.get( 7 ) );
        assertEquals( "nine", one.get( 8 ) );
        List<String> two = Arrays.asList( list.get( 9 ) );
        assertEquals( "ten", two.get( 0 ) );
    }

    @Test
    public void testList10() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ), list.get( 5 ), list.get( 6 ), list.get( 7 ), list.get( 8 ), list.get( 9 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        assertEquals( "seven", one.get( 6 ) );
        assertEquals( "eight", one.get( 7 ) );
        assertEquals( "nine", one.get( 8 ) );
        assertEquals( "ten", one.get( 9 ) );
    }

    @Test
    public void testList11() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ), list.get( 5 ), list.get( 6 ), list.get( 7 ), list.get( 8 ), list.get( 9 ), list.get( 10 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        assertEquals( "seven", one.get( 6 ) );
        assertEquals( "eight", one.get( 7 ) );
        assertEquals( "nine", one.get( 8 ) );
        assertEquals( "ten", one.get( 9 ) );
        assertEquals( "eleven", one.get( 10 ) );
    }

    @Test
    public void testList12() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ), list.get( 5 ), list.get( 6 ), list.get( 7 ), list.get( 8 ), list.get( 9 ), list.get( 10 ), list.get( 11 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        assertEquals( "seven", one.get( 6 ) );
        assertEquals( "eight", one.get( 7 ) );
        assertEquals( "nine", one.get( 8 ) );
        assertEquals( "ten", one.get( 9 ) );
        assertEquals( "eleven", one.get( 10 ) );
        assertEquals( "twelve", one.get( 11 ) );
    }

    @Test
    public void testList13() {
        List<String> list = Arrays.asList( "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten" );

        List<String> one = Arrays.asList( list.get( 0 ), list.get( 1 ), list.get( 2 ), list.get( 3 ), list.get( 4 ), list.get( 5 ), list.get( 6 ), list.get( 7 ), list.get( 8 ), list.get( 9 ), list.get( 10 ), list.get( 11 ), list.get( 12 ) );
        assertEquals( "one", one.get( 0 ) );
        assertEquals( "two", one.get( 1 ) );
        assertEquals( "three", one.get( 2 ) );
        assertEquals( "four", one.get( 3 ) );
        assertEquals( "five", one.get( 4 ) );
        assertEquals( "six", one.get( 5 ) );
        assertEquals( "seven", one.get( 6 ) );
        assertEquals( "eight", one.get( 7 ) );
        assertEquals( "nine", one.get( 8 ) );
        assertEquals( "ten", one.get( 9 ) );
        assertEquals