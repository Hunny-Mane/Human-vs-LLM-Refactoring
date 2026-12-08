t.getLuceneDescription());
                                assertThat(result.getTime(), greaterThan(0L));
                            }
                            CollectorResult result = searchProfiles.getCollectorResult();
                            assertThat(result.getName(), is(not(emptyOrNullString())));
                            assertThat(result.getTime(), greaterThan(0L));
                        }
                        SearchProfileDfsPhaseResult searchProfileDfsPhaseResult = shard.getValue().getSearchProfileDfsPhaseResult();
                        assertThat(searchProfileDfsPhaseResult, is(notNullValue()));
                        for (QueryProfileShardResult queryProfileShardResult : searchProfileDfsPhaseResult.getQueryProfileShardResult()) {
                            for (ProfileResult result : queryProfileShardResult.getQueryResults()) {
                                assertNotNull(result.getQueryName());
                                assertNotNull(result.getLuceneDescription());
                                assertThat(result.getTime(), greaterThan(0L));
                            }
                            CollectorResult result = queryProfileShardResult.getCollectorResult();
                            assertThat(result.getName(), is(not(emptyOrNullString())));
                            assertThat(result.getTime(), greaterThan(0L));
                        }
                        ProfileResult statsResult = searchProfileDfsPhaseResult.getDfsShardResult();
                        assertThat(statsResult.getQueryName(), equalTo("statistics"));
                    }
            );
        }
    }
}