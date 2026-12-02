package eu.europa.ec.itb.shacl.webhook;

import eu.europa.ec.itb.shacl.gitb.ValidationServiceImpl;
import eu.europa.ec.itb.shacl.rest.gitb.GitbRestValidationController;
import eu.europa.ec.itb.validation.commons.gitb.RequestContext;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import static org.junit.jupiter.api.Assertions.*;

class GitbStatisticReportingAspectTest {

    @Test
    void testGitbRestPointcut() {
        final int[] calls = {0, 0, 0};
        // Use subclasses as AspectJ proxies cannot be made over Mockito mocks and spies.
        var target = new GitbRestValidationController() {
            @Override
            public com.gitb.model.vs.ValidationResponse validate(String domain, com.gitb.model.vs.ValidateRequest request, HttpServletRequest httpRequest, String gitbLocale) {
                assertEquals(1, calls[0]); // The aspect is expected to have been called before the method.
                calls[1]++;
                return null;
            }
        };
        var aspect = new StatisticReportingAspect() {
            @Override
            public void getGitbRestCallContext(JoinPoint joinPoint) {
                assertEquals("domain1", joinPoint.getArgs()[0]);
                calls[0]++;
            }

            @Override
            public void getSoapCallContext(JoinPoint joinPoint) {
                calls[2]++;
            }
        };
        var aspectFactory = new AspectJProxyFactory(target);
        aspectFactory.addAspect(aspect);
        GitbRestValidationController controller = aspectFactory.getProxy();
        controller.validate("domain1", null, null, null);
        assertEquals(1, calls[0]);
        assertEquals(1, calls[1]);
        assertEquals(0, calls[2]);
    }

    @Test
    void testSoapPointcutNotTriggeredByGitbRestCall() {
        final int[] calls = {0, 0};
        var target = new ValidationServiceImpl(null, null) {
            @Override
            public com.gitb.vs.ValidationResponse validate(com.gitb.vs.ValidateRequest validateRequest, RequestContext requestContext) {
                return null;
            }
        };
        var aspect = new StatisticReportingAspect() {
            @Override
            public void getSoapCallContext(JoinPoint joinPoint) {
                calls[0]++;
            }

            @Override
            public void getGitbRestCallContext(JoinPoint joinPoint) {
                calls[1]++;
            }
        };
        var aspectFactory = new AspectJProxyFactory(target);
        aspectFactory.setProxyTargetClass(true);
        aspectFactory.addAspect(aspect);
        ValidationServiceImpl service = aspectFactory.getProxy();
        // The call made by the GITB REST API.
        service.validate(new com.gitb.vs.ValidateRequest(), RequestContext.empty());
        assertEquals(0, calls[0]);
        // The call made by the SOAP API.
        service.validate(new com.gitb.vs.ValidateRequest());
        assertEquals(1, calls[0]);
        assertEquals(0, calls[1]);
    }

}
