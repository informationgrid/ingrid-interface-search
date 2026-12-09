/*-
 * **************************************************-
 * ingrid-interface-search
 * ==================================================
 * Copyright (C) 2014 - 2026 wemove digital solutions GmbH
 * ==================================================
 * Licensed under the EUPL, Version 1.2 or – as soon they will be
 * approved by the European Commission - subsequent versions of the
 * EUPL (the "Licence");
 *
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 * https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and
 * limitations under the Licence.
 * **************************************************#
 */
package de.ingrid.iface.opensearch;

import de.ingrid.utils.IngridHit;
import de.ingrid.utils.IngridHitDetail;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OpensearchServletModTimeTest {

    private TimeZone defaultTimeZone;

    @BeforeEach
    void setBerlinTimeZone() {
        defaultTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Berlin"));
    }

    @AfterEach
    void restoreTimeZone() {
        TimeZone.setDefault(defaultTimeZone);
    }

    @Test
    void formatsCompactTimestamp() {
        assertEquals("2023-02-28T15:22:59.000+01:00", getModTimeString("20230228152259000", null));
    }

    @Test
    void formatsIsoTimestamp() {
        assertEquals("2026-10-05T02:00:00.000+02:00", getModTimeString("2026-10-05T00:00:00.000Z", null));
    }

    @Test
    void fallsBackToModTimeWhenMetadataTimeIsMissing() {
        assertEquals("2023-02-28T15:22:59.000+01:00", getModTimeString(null, "20230228152259000"));
    }

    @Test
    void returnsEmptyStringForInvalidTimestamp() {
        assertEquals("", getModTimeString("not-a-date", null));
    }

    @Test
    void returnsEmptyStringWhenTimestampIsMissing() {
        assertEquals("", getModTimeString(null, null));
    }

    private String getModTimeString(String metadataTime, String modTime) {
        IngridHitDetail detail = new IngridHitDetail();
        if (metadataTime != null) {
            detail.put("t01_object.metadata_time", metadataTime);
        }
        if (modTime != null) {
            detail.put("t01_object.mod_time", modTime);
        }
        IngridHit hit = new IngridHit();
        hit.setHitDetail(detail);
        return new OpensearchServlet().getModTimeString(hit);
    }
}