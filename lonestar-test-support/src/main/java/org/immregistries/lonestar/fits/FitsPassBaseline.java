package org.immregistries.lonestar.fits;

import com.google.gson.Gson;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The reviewed FITS cases that must continue to pass in ordinary builds. */
/******************************************************************************/
/* FitsPassBaseline.java                                                      */
/*                                                                            */
/* Records and checks the set of FITS cases expected to keep passing.         */
/******************************************************************************/
public final class FitsPassBaseline {
    private List<CaseIdentity> requiredPassingCases = new ArrayList<CaseIdentity>();

    /**************************************************************************/
    /* Loads data from the supplied source.                                   */
    /**************************************************************************/
    public static FitsPassBaseline load() throws Exception {
        InputStream input = FitsPassBaseline.class.getClassLoader().getResourceAsStream("fits/pass-baseline.json");
        if (input == null) {
            throw new IllegalStateException("Missing fits/pass-baseline.json");
        }
        try {
            byte[] bytes = new byte[0];
            java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            bytes = output.toByteArray();
            return new Gson().fromJson(new String(bytes, StandardCharsets.UTF_8), FitsPassBaseline.class);
        } finally {
            input.close();
        }
    }

    public List<CaseIdentity> getRequiredPassingCases() {
        return requiredPassingCases;
    }

    /**************************************************************************/
    /* Checks whether the collection contains the supplied value.             */
    /**************************************************************************/
    public boolean contains(FitsTestCase fixture) {
        return identities().contains(CaseIdentity.from(fixture));
    }

    public void setRequiredPassingCases(List<CaseIdentity> requiredPassingCases) {
        this.requiredPassingCases = requiredPassingCases;
    }

    /**************************************************************************/
    /* Collects fixture identities for baseline comparison.                   */
    /**************************************************************************/
    public Set<CaseIdentity> identities() {
        return new HashSet<CaseIdentity>(requiredPassingCases);
    }

    /**************************************************************************/
    /* FitsPassBaseline.java: CaseIdentity                                    */
    /*                                                                        */
    /* Identifies a frozen fixture case in the passing regression baseline.   */
    /**************************************************************************/
    public static final class CaseIdentity implements Comparable<CaseIdentity> {
        private String testPlanId;
        private String groupName;
        private String uid;

        /**********************************************************************/
        /* Constructs a value from the supplied source data.                  */
        /**********************************************************************/
        public static CaseIdentity from(FitsTestCase fixture) {
            CaseIdentity identity = new CaseIdentity();
            identity.testPlanId = fixture.getTestPlanId();
            identity.groupName = fixture.getGroupName();
            identity.uid = fixture.getUid();
            return identity;
        }

        public String getTestPlanId() {
            return testPlanId;
        }

        public String getGroupName() {
            return groupName;
        }

        public String getUid() {
            return uid;
        }

        /**********************************************************************/
        /* Compares this value with another value to determine ordering.      */
        /**********************************************************************/
        public int compareTo(CaseIdentity other) {
            return key().compareTo(other.key());
        }

        /**********************************************************************/
        /* Checks whether the supplied object represents the same value.      */
        /**********************************************************************/
        @Override
        public boolean equals(Object value) {
            return value instanceof CaseIdentity && key().equals(((CaseIdentity) value).key());
        }

        /**********************************************************************/
        /* Computes a hash code for value-based comparisons.                  */
        /**********************************************************************/
        @Override
        public int hashCode() {
            return key().hashCode();
        }

        /**********************************************************************/
        /* Builds a stable lookup key.                                        */
        /**********************************************************************/
        private String key() {
            return value(testPlanId) + "\n" + value(groupName) + "\n" + value(uid);
        }

        /**********************************************************************/
        /* Returns the represented value.                                     */
        /**********************************************************************/
        private static String value(String value) {
            return value == null ? "" : value;
        }
    }
}