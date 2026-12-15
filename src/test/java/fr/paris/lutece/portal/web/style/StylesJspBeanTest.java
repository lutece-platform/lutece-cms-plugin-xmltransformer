/*
 * Copyright (c) 2002-2022, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.portal.web.style;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.Random;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.paris.lutece.portal.business.style.Style;
import fr.paris.lutece.portal.business.style.StyleHome;
import fr.paris.lutece.portal.business.stylesheet.StyleSheet;
import fr.paris.lutece.portal.business.stylesheet.StyleSheetHome;
import fr.paris.lutece.portal.business.right.Right;
import fr.paris.lutece.portal.business.user.AdminUser;
import fr.paris.lutece.portal.service.admin.AccessDeniedException;
import fr.paris.lutece.portal.service.i18n.I18nService;
import fr.paris.lutece.portal.service.message.AdminMessage;
import fr.paris.lutece.portal.service.message.AdminMessageService;
import fr.paris.lutece.test.AdminUserUtils;
import fr.paris.lutece.portal.web.cdi.mvc.Models;
import fr.paris.lutece.portal.web.constants.Parameters;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.test.mocks.MockHttpServletRequest;
import fr.paris.lutece.test.mocks.MockHttpServletResponse;
import fr.paris.lutece.portal.web.stylesheet.StyleSheetJspBean;
import jakarta.inject.Inject;

/**
 * StylesJspBeanTest Test Class
 *
 */
public class StylesJspBeanTest extends LuteceTestCase
{
    @Inject
    private StylesJspBean instance;
    private Style style;
    @Inject
    private Models models;  
        
    
    @BeforeEach
    protected void setUp( ) throws Exception
    {
        style = new Style( );
        int nId = StyleHome.getStylesList( ).stream( ).map( Style::getId ).max( Integer::compare ).orElse( 0 ) + 1;
        style.setId( nId );
        style.setDescription( getRandomName( ) );
        style.setPortalComponentId( 2 );
        StyleHome.create( style );
       
    }

    @AfterEach
    protected void tearDown( ) throws Exception
    {
        StyleHome.remove( style.getId( ) );
    }

    private String getRandomName( )
    {
        Random rand = new SecureRandom( );
        BigInteger bigInt = new BigInteger( 128, rand );
        return "junit" + bigInt.toString( 36 );
    }

    /**
     * Test of getStylesManagement method, of class fr.paris.lutece.portal.web.style.StylesJspBean.
     */
    @Test
    public void testGetStylesManagement( ) throws AccessDeniedException
    {
        System.out.println( "getStylesManagement" );

        MockHttpServletRequest request = new MockHttpServletRequest( );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );       
        instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );        	

        assertTrue( StringUtils.isNotEmpty( instance.getStylesManagement( models, request ) ) );
    }

    /**
     * Test of getCreateStyle method, of class fr.paris.lutece.portal.web.style.StylesJspBean.
     */
    @Test
    public void testGetCreateStyle( ) throws AccessDeniedException
    {
        String html = instance.getCreateStyle( models );
        assertNotNull( html );
    }

    /**
     * Test of doCreateStyle method, of fr.paris.lutece.portal.web.style.StylesJspBean.
     * 
     * @throws AccessDeniedException
     */
    @Test
    public void testDoCreateStyle( ) throws AccessDeniedException
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );       
        instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );        	

        int nId = StyleHome.getStylesList( ).stream( ).map( Style::getId ).max( Integer::compare ).orElse( 0 ) + 1;
        request.addParameter( "id", Integer.toString( nId ) );
        String name = getRandomName( );
        request.addParameter( "description", name );
        String portalComponantId = "1";
        request.addParameter( "PortalComponentId", portalComponantId );
        request.addParameter( "action", "createStyle" );

        try
        {    	
            instance.processController(request, new MockHttpServletResponse( ));
            AdminMessage message = AdminMessageService.getMessage( request );
            assertNull( message );
            Style stored = StyleHome.findByPrimaryKey( nId );
            assertNotNull( stored );
            assertEquals( nId, stored.getId( ) );
        }
        finally
        {
            StyleHome.remove( nId );
        }
    }
    /**
     * Test of getModifyStyle method, of class fr.paris.lutece.portal.web.style.StylesJspBean.
     */
    @Test
    public void testGetModifyStyle( ) throws AccessDeniedException
    {
        int nStyleId = style.getId( );
        String html = instance.getModifyStyle(nStyleId , models, new MockHttpServletRequest( ) );
        assertNotNull( html );
    }

    @Test
    public void testGetModifyStyleUnknownId( ) throws AccessDeniedException
    {
        int nUnknownId = style.getId( ) + 1000;
        MockHttpServletRequest request = new MockHttpServletRequest( );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );
        instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );
        request.addParameter( "id", Integer.toString( nUnknownId ) );
        request.addParameter( "view", "getModifyStyle" );

        instance.processController( request, new MockHttpServletResponse( ) );

        AdminMessage message = AdminMessageService.getMessage( request );
        assertNotNull( message );
        assertEquals( AdminMessage.TYPE_STOP, message.getType( ) );
        assertMessageStyleNotFound( message );
    }

    /**
     * Test of doModifyStyle method, of fr.paris.lutece.portal.web.style.StylesJspBean.
     * 
     * @throws AccessDeniedException
     */
    @Test
    public void testDoModifyStyle( ) throws AccessDeniedException
    {
        int nStyleId = style.getId( );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );       
        instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );        	

        request.addParameter( "id", Integer.toString( nStyleId ) );
        request.addParameter( "portalComponentId", Integer.toString( style.getPortalComponentId( ) ) );
        request.addParameter( "description", style.getDescription( ) + "_mod" );       
        
        request.addParameter( "action", "modifyStyle" );

        instance.processController(request, new MockHttpServletResponse( ));
     
        AdminMessage message = AdminMessageService.getMessage( request );
        assertNull( message );
        Style stored = StyleHome.findByPrimaryKey( style.getId( ) );
        assertNotNull( stored );
        assertEquals( style.getId( ), stored.getId( ) );
        assertEquals( style.getDescription( ) + "_mod", stored.getDescription( ) );
    }
    @Test
    public void testDoModifyStyleUnknownId( ) throws AccessDeniedException
    {
        int nUnknownId = style.getId( ) + 1000;
        MockHttpServletRequest request = new MockHttpServletRequest( );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );
        instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );

        request.addParameter( "id", Integer.toString( nUnknownId ) );
        request.addParameter( "portalComponentId", Integer.toString( style.getPortalComponentId( ) ) );
        request.addParameter( "description", getRandomName( ) );
        request.addParameter( "action", "modifyStyle" );

        instance.processController( request, new MockHttpServletResponse( ) );

        AdminMessage message = AdminMessageService.getMessage( request );
        assertNotNull( message );
        assertEquals( AdminMessage.TYPE_STOP, message.getType( ) );
        assertMessageStyleNotFound( message );
        assertNull( StyleHome.findByPrimaryKey( nUnknownId ) );
    }

    private void assertMessageStyleNotFound( AdminMessage message )
    {
        String strExpected = I18nService.getLocalizedString( "xmltransformer.message.styleNotFound", Locale.ENGLISH );
        assertTrue( StringUtils.isNotBlank( strExpected ) );
        assertEquals( strExpected, message.getText( Locale.ENGLISH ) );
    }

    /**
     * Test of getConfirmRemoveStyle method, of class fr.paris.lutece.portal.web.style.StylesJspBean.
     */
    @Test
    public void testGetConfirmRemoveStyle( ) throws AccessDeniedException
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( Parameters.STYLE_ID, Integer.toString( style.getId( ) ) );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );

        instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );
        // through the controller, as the admin page does: the action methods need the response it sets
        request.addParameter( "id", Integer.toString( style.getId( ) ) );
        request.addParameter( "view", "getConfirmRemoveStyle" );
        instance.processController( request, new MockHttpServletResponse( ) );
        AdminMessage message = AdminMessageService.getMessage( request );
        assertNotNull( message );
    }
    @Test
    public void testGetConfirmRemoveStyleWithStyleSheet( ) throws AccessDeniedException
    {
        StyleSheet stylesheet = new StyleSheet( );
        String randomName = getRandomName( );
        stylesheet.setDescription( randomName );
        stylesheet.setModeId( 1 );
        stylesheet.setStyleId( style.getId( ) );
        stylesheet.setFile( "file" );
        stylesheet.setSource( "<a/>".getBytes( ) );
        StyleSheetHome.create( stylesheet );
        try
        {
            // an administrator who also manages the stylesheets is sent to the removal of the stylesheet first
            MockHttpServletRequest request = new MockHttpServletRequest( );
            registerAdminWithRights( request, StylesJspBean.RIGHT_MANAGE_STYLE, StyleSheetJspBean.RIGHT_MANAGE_STYLESHEET );
            instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );        	
            request.addParameter( "id", Integer.toString( style.getId( ) ) );
            request.addParameter( "view", "getConfirmRemoveStyle" );
            String [ ] location = new String [ 1 ];
            instance.processController( request, new MockHttpServletResponse( )
            {
                @Override
                public void sendRedirect( String strLocation )
                {
                    location [0] = strLocation;
                }
            } );
            assertNotNull( location [0] );
            assertTrue( location [0].contains( "ManageStyleSheets.jsp?view=confirmRemoveStyleSheet" ), location [0] );
            assertTrue( location [0].contains( Parameters.STYLESHEET_ID + "=" + stylesheet.getId( ) ), location [0] );
            assertTrue( location [0].contains( Parameters.STYLE_ID + "=" + style.getId( ) ), location [0] );
        }
        finally
        {
            StyleSheetHome.remove( stylesheet.getId( ) );
        }
    }

    /**
     * An administrator who manages the styles only is told to remove the stylesheets first, not sent to the stylesheet
     * screens (access denied there).
     *
     * @throws AccessDeniedException
     *             never with the right registered
     */
    @Test
    public void testGetConfirmRemoveStyleWithStyleSheetWithoutStyleSheetRight( ) throws AccessDeniedException
    {
        StyleSheet stylesheet = new StyleSheet( );
        stylesheet.setDescription( getRandomName( ) );
        stylesheet.setModeId( 1 );
        stylesheet.setStyleId( style.getId( ) );
        stylesheet.setFile( "file" );
        stylesheet.setSource( "<a/>".getBytes( ) );
        StyleSheetHome.create( stylesheet );
        try
        {
            MockHttpServletRequest request = new MockHttpServletRequest( );
            AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );
            instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );
            request.addParameter( "id", Integer.toString( style.getId( ) ) );
            request.addParameter( "view", "getConfirmRemoveStyle" );
            String [ ] location = new String [ 1 ];
            instance.processController( request, new MockHttpServletResponse( )
            {
                @Override
                public void sendRedirect( String strLocation )
                {
                    location [0] = strLocation;
                }
            } );
            assertNotNull( location [0] );
            assertFalse( location [0].contains( "ManageStyleSheets.jsp" ), location [0] );
            AdminMessage message = AdminMessageService.getMessage( request );
            assertNotNull( message );
            assertEquals( AdminMessage.TYPE_STOP, message.getType( ) );
            assertNotNull( StyleHome.findByPrimaryKey( style.getId( ) ) );
        }
        finally
        {
            StyleSheetHome.remove( stylesheet.getId( ) );
        }
    }

    /**
     * Registers an administrator holding the given rights.
     *
     * @param request
     *            the request
     * @param rights
     *            the rights
     */
    private static void registerAdminWithRights( MockHttpServletRequest request, String... rights )
    {
        AdminUser user = new AdminUser( );
        AdminUserUtils.registerAdminUserWithRight( request, user, rights [0] );
        java.util.Map<String, Right> mapRights = new java.util.HashMap<>( user.getRights( ) );
        for ( String strRight : rights )
        {
            Right right = new Right( );
            right.setId( strRight );
            mapRights.put( strRight, right );
        }
        user.setRights( mapRights );
    }

    /**
     * Test of doRemoveStyle method, of fr.paris.lutece.portal.web.style.StylesJspBean.
     * 
     * @throws AccessDeniedException
     */
    @Test
    public void testDoRemoveStyle( ) throws AccessDeniedException
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );
        instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );
        request.addParameter( "id", Integer.toString( style.getId( ) ) );
        // through the controller, as the admin page does: the action methods need the response it sets
        request.addParameter( "action", "removeStyle" );
        instance.processController( request, new MockHttpServletResponse( ) );
        assertNull( StyleHome.findByPrimaryKey( style.getId( ) ) );
    }

    /**
     * The list and the modification form write the style name escaped once, as text.
     *
     * @throws AccessDeniedException
     *             never with the right registered
     */
    @Test
    public void testStyleNameWrittenAsText( ) throws AccessDeniedException
    {
        style.setDescription( "junit <b>name</b> & co" );
        StyleHome.update( style );
        MockHttpServletRequest request = new MockHttpServletRequest( );
        AdminUserUtils.registerAdminUserWithRight( request, new AdminUser( ), StylesJspBean.RIGHT_MANAGE_STYLE );
        instance.init( request, StylesJspBean.RIGHT_MANAGE_STYLE );

        for ( String strHtml : new String [ ] { instance.getStylesManagement( models, request ), instance.getModifyStyle( style.getId( ), models, request ) } )
        {
            assertTrue( strHtml.contains( "junit &lt;b&gt;name&lt;/b&gt; &amp; co" ), strHtml );
            assertFalse( strHtml.contains( "<b>name</b>" ) );
            assertFalse( strHtml.contains( "&amp;lt;" ) );
        }
        // the row actions of the list are named after the style
        assertTrue( instance.getStylesManagement( models, request ).contains( " junit &lt;b&gt;name&lt;/b&gt; &amp; co\"" ) );
    }
}
