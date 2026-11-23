/*
 * Copyright (C) 2026 European Union
 *
 * Licensed under the EUPL, Version 1.2 or - as soon they will be approved by the European Commission - subsequent
 * versions of the EUPL (the "Licence"); You may not use this work except in compliance with the Licence.
 *
 * You may obtain a copy of the Licence at:
 *
 * https://interoperable-europe.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the Licence is distributed on an
 * "AS IS" basis, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the Licence for
 * the specific language governing permissions and limitations under the Licence.
 */

package eu.europa.ec.itb.shacl.rest.gitb;

import com.gitb.model.vs.GetModuleDefinitionResponse;
import com.gitb.model.vs.ValidateRequest;
import com.gitb.model.vs.ValidationResponse;
import eu.europa.ec.itb.shacl.DomainConfig;
import eu.europa.ec.itb.shacl.gitb.ValidationServiceImpl;
import eu.europa.ec.itb.validation.commons.RateLimitPolicy;
import eu.europa.ec.itb.validation.commons.RateLimited;
import eu.europa.ec.itb.validation.commons.gitb.GitbValidationService;
import eu.europa.ec.itb.validation.commons.gitb.RequestContext;
import eu.europa.ec.itb.validation.commons.web.rest.gitb.BaseGitbRestController;
import eu.europa.ec.itb.validation.commons.web.SoapRequestHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller realising the REST variant of the GITB validation service API.
 */
@Tag(name = "/{domain}/api/gitb", description = "The GITB validation service API (REST variant), used for calls by the Interoperability Test Bed.")
@RestController
public class GitbRestValidationController extends BaseGitbRestController<DomainConfig> {

    @Autowired
    private ApplicationContext ctx = null;

    /**
     * Get the validation service's definition.
     *
     * @param domain The relevant domain.
     * @return The module definition.
     */
    @Operation(summary = "Get the module definition (GITB API).", description = "Describes the inputs expected by the validation service.")
    @ApiResponse(responseCode = "200", description = "Success", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
    @ApiResponse(responseCode = "404", description = "Not found (for an invalid domain value)", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
    @GetMapping(value = "/{domain}/api/gitb/getModuleDefinition", consumes = MediaType.ALL_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public GetModuleDefinitionResponse getModuleDefinition(@PathVariable("domain") String domain) {
        return doGetModuleDefinition(domain);
    }

    /**
     * Validate the provided input.
     *
     * @param domain The relevant domain.
     * @param request The GITB validation request.
     * @param httpRequest The HTTP request.
     * @return The validation response.
     */
    @Operation(summary = "Validate (GITB API).", description = "Validate the provided inputs and return the validation report.")
    @ApiResponse(responseCode = "200", description = "Success", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
    @ApiResponse(responseCode = "500", description = "Error (If a problem occurred with processing the request)", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
    @ApiResponse(responseCode = "404", description = "Not found (for an invalid domain value)", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
    @PostMapping(value = "/{domain}/api/gitb/validate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @RateLimited(policy = RateLimitPolicy.GITB_REST_VALIDATE)
    public ValidationResponse validate(@PathVariable("domain") String domain, @RequestBody ValidateRequest request, HttpServletRequest httpRequest,
                                       @Parameter(description = "The locale of the call's session, used when no 'locale' input is provided.") @RequestHeader(value = SoapRequestHelper.GITB_LOCALE_HEADER, required = false) String gitbLocale) {
        return doValidate(domain, request, new RequestContext(gitbLocale));
    }

    /**
     * @see BaseGitbRestController#getValidationService(eu.europa.ec.itb.validation.commons.config.WebDomainConfig, eu.europa.ec.itb.validation.commons.config.WebDomainConfig)
     */
    @Override
    protected GitbValidationService getValidationService(DomainConfig resolved, DomainConfig requested) {
        return ctx.getBean(ValidationServiceImpl.class, resolved, requested);
    }

}
